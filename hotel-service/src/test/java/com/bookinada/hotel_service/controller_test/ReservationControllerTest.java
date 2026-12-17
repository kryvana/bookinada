package com.bookinada.hotel_service.controller_test;

import com.bookinada.hotel_service.controller.ReservationController;
import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomUnavailableException;
import com.bookinada.hotel_service.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Web-layer tests for GET /reservations/{reservationId}; ReservationService is a Mockito mock. */
@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    private static final UUID RESERVATION_ID = UUID.fromString("c7d9e1f3-5a2b-4c6d-9e8f-0a1b2c3d4e5f");
    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");
    private static final UUID ROOM_ID = UUID.fromString("8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b");
    private static final String URL = "/reservations/{reservationId}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    private static Reservation sampleReservation() {
        Room room = new Room(ROOM_ID, HOTEL_ID, "Double Deluxe", 2, new BigDecimal("120.00"));
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        return Reservation.create(RESERVATION_ID, UUID.randomUUID(), room, stay, 2, new GuestDetails("Jane", "Doe"));
    }

    @Test
    void getReservation_existing_returns200WithExactlyTheContractFields() throws Exception {
        when(reservationService.getReservation(RESERVATION_ID)).thenReturn(sampleReservation());

        // Field names and shape from the contract's HotelReservation schema.
        mockMvc.perform(get(URL, RESERVATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(RESERVATION_ID.toString()))
                .andExpect(jsonPath("$.hotelId").value(HOTEL_ID.toString()))
                .andExpect(jsonPath("$.roomId").value(ROOM_ID.toString()))
                .andExpect(jsonPath("$.checkIn").value("2026-12-20"))
                .andExpect(jsonPath("$.checkOut").value("2026-12-23"))
                .andExpect(jsonPath("$.numGuests").value(2))
                .andExpect(jsonPath("$.guestDetails.firstName").value("Jane"))
                .andExpect(jsonPath("$.guestDetails.lastName").value("Doe"))
                .andExpect(jsonPath("$.totalPrice").value(360.00));
    }

    @Test
    void getReservation_responseDoesNotExposeInternalFields() throws Exception {
        when(reservationService.getReservation(RESERVATION_ID)).thenReturn(sampleReservation());

        // userId is internal (who booked) and not part of the contract; dates are flat, not a nested "stay".
        mockMvc.perform(get(URL, RESERVATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").doesNotExist())
                .andExpect(jsonPath("$.stay").doesNotExist())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.numberOfGuests").doesNotExist());
    }

    @Test
    void getReservation_unknownId_returns404ReservationNotFound() throws Exception {
        when(reservationService.getReservation(RESERVATION_ID))
                .thenThrow(new ReservationNotFoundException("Reservation " + RESERVATION_ID + " was not found"));

        mockMvc.perform(get(URL, RESERVATION_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESERVATION_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Reservation " + RESERVATION_ID + " was not found"));
    }

    @Test
    void getReservation_malformedId_returns400NamingReservationId() throws Exception {
        mockMvc.perform(get(URL, "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Invalid value 'banana' for parameter 'reservationId'"));

        verifyNoInteractions(reservationService);
    }

    // ---------- POST /hotels/{hotelId}/rooms/{roomId}/reservations ----------

    private static final String POST_URL = "/hotels/{hotelId}/rooms/{roomId}/reservations";
    private static final UUID DEMO_USER = UUID.fromString("9d8c7b6a-0000-4000-8000-000000000099");
    private static final DateRange DEC_20_23 = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
    private static final GuestDetails JANE = new GuestDetails("Jane", "Doe");

    private static final String VALID_BODY = """
            {"checkIn": "2026-12-20", "checkOut": "2026-12-23", "numGuests": 2,
             "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
            """;

    private org.springframework.test.web.servlet.ResultActions postBody(String body) throws Exception {
        return mockMvc.perform(post(POST_URL, HOTEL_ID, ROOM_ID).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void serviceThrows(RuntimeException ex) {
        when(reservationService.createReservation(any(), any(), any(), any(), any(), anyInt())).thenThrow(ex);
    }

    @Test
    void createReservation_valid_returns201WithLocationAndBody() throws Exception {
        when(reservationService.createReservation(DEMO_USER, HOTEL_ID, ROOM_ID, DEC_20_23, JANE, 2))
                .thenReturn(sampleReservation());

        postBody(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/reservations/" + RESERVATION_ID))
                .andExpect(jsonPath("$.reservationId").value(RESERVATION_ID.toString()))
                .andExpect(jsonPath("$.hotelId").value(HOTEL_ID.toString()))
                .andExpect(jsonPath("$.roomId").value(ROOM_ID.toString()))
                .andExpect(jsonPath("$.checkIn").value("2026-12-20"))
                .andExpect(jsonPath("$.checkOut").value("2026-12-23"))
                .andExpect(jsonPath("$.numGuests").value(2))
                .andExpect(jsonPath("$.guestDetails.firstName").value("Jane"))
                .andExpect(jsonPath("$.totalPrice").value(360.00))
                .andExpect(jsonPath("$.userId").doesNotExist());
    }

    @Test
    void createReservation_userIdComesFromServerNotFromBody() throws Exception {
        when(reservationService.createReservation(any(), any(), any(), any(), any(), anyInt())).thenReturn(sampleReservation());

        // A client trying to book in someone else's name: the field must be ignored.
        postBody("""
                {"checkIn": "2026-12-20", "checkOut": "2026-12-23", "numGuests": 2,
                 "guestDetails": {"firstName": "Jane", "lastName": "Doe"},
                 "userId": "11111111-1111-4111-8111-111111111111"}
                """).andExpect(status().isCreated());

        verify(reservationService).createReservation(eq(DEMO_USER), eq(HOTEL_ID), eq(ROOM_ID), eq(DEC_20_23), eq(JANE), eq(2));
    }

    @Test
    void createReservation_roomTaken_returns409() throws Exception {
        serviceThrows(new RoomUnavailableException("Room " + ROOM_ID + " is not available for these dates"));

        postBody(VALID_BODY)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_UNAVAILABLE"));
    }

    @Test
    void createReservation_roomNotFound_returns404() throws Exception {
        serviceThrows(new RoomNotFoundException("Room " + ROOM_ID + " was not found"));

        postBody(VALID_BODY)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_FOUND"));
    }

    @Test
    void createReservation_tooManyGuests_returns422() throws Exception {
        serviceThrows(new CapacityExceededException("Room " + ROOM_ID + " does not have enough capacity for 5 guests"));

        postBody(VALID_BODY)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("GUESTS_EXCEED_CAPACITY"));
    }

    @Test
    void createReservation_checkOutBeforeCheckIn_returns422WithoutCallingService() throws Exception {
        postBody("""
                {"checkIn": "2026-12-23", "checkOut": "2026-12-20", "numGuests": 2,
                 "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
                """)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_DATES"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_missingCheckIn_returns400() throws Exception {
        postBody("""
                {"checkOut": "2026-12-23", "numGuests": 2, "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_missingNumGuests_returns400NotInternalError() throws Exception {
        postBody("""
                {"checkIn": "2026-12-20", "checkOut": "2026-12-23", "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("numGuests is required"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_blankFirstName_returns400() throws Exception {
        postBody("""
                {"checkIn": "2026-12-20", "checkOut": "2026-12-23", "numGuests": 2,
                 "guestDetails": {"firstName": "  ", "lastName": "Doe"}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("First name must not be blank"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_malformedJson_returns400InContractFormat() throws Exception {
        postBody("{\"checkIn\": ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_numGuestsNotANumber_returns400InContractFormat() throws Exception {
        postBody("""
                {"checkIn": "2026-12-20", "checkOut": "2026-12-23", "numGuests": "two",
                 "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_noBody_returns400InContractFormat() throws Exception {
        mockMvc.perform(post(POST_URL, HOTEL_ID, ROOM_ID).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void createReservation_malformedHotelId_returns400() throws Exception {
        mockMvc.perform(post(POST_URL, "banana", ROOM_ID).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'banana' for parameter 'hotelId'"));

        verifyNoInteractions(reservationService);
    }
}
