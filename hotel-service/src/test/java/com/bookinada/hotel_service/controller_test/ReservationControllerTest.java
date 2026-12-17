package com.bookinada.hotel_service.controller_test;

import com.bookinada.hotel_service.controller.ReservationController;
import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
