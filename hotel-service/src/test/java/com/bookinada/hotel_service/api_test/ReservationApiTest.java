package com.bookinada.hotel_service.api_test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end through all real layers (controller, service, in-memory repositories, sample data).
 * Each test gets a fresh application, so bookings made in one test do not leak into another.
 *
 * Sample data: Hotel Avenida's Double Deluxe (capacity 2, 120.00/night) is already booked 20-23 Dec.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ReservationApiTest {

    private static final String AVENIDA = "3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23";
    private static final String DOUBLE_DELUXE = "8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b";
    private static final String THAMES_SINGLE = "1a2b3c4d-0000-4000-8000-000000000004";
    private static final String URL = "/hotels/{hotelId}/rooms/{roomId}/reservations";

    @Autowired
    private MockMvc mockMvc;

    private static String body(String checkIn, String checkOut, int numGuests) {
        return """
                {"checkIn": "%s", "checkOut": "%s", "numGuests": %d,
                 "guestDetails": {"firstName": "Jane", "lastName": "Doe"}}
                """.formatted(checkIn, checkOut, numGuests);
    }

    private org.springframework.test.web.servlet.ResultActions book(String hotel, String room, String json) throws Exception {
        return mockMvc.perform(post(URL, hotel, room).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createdReservation_canBeFetchedViaItsLocation() throws Exception {
        MvcResult created = book(AVENIDA, DOUBLE_DELUXE, body("2026-12-24", "2026-12-26", 2))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(240.00)) // 2 nights x 120
                .andReturn();

        // Location contains the context path (/api); MockMvc works without it.
        String location = created.getResponse().getHeader("Location");
        mockMvc.perform(get(location.replaceFirst("^/api", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checkIn").value("2026-12-24"))
                .andExpect(jsonPath("$.guestDetails.lastName").value("Doe"));
    }

    @Test
    void overlappingTheSampleBooking_returns409() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-22", "2026-12-24", 2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_UNAVAILABLE"));
    }

    @Test
    void bookingTheSameStayTwice_secondGets409() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-26", "2026-12-28", 1)).andExpect(status().isCreated());
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-26", "2026-12-28", 1)).andExpect(status().isConflict());
    }

    @Test
    void backToBackWithSampleBooking_isAllowed() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-23", "2026-12-25", 2)).andExpect(status().isCreated());
    }

    @Test
    void newBooking_makesRoomDisappearFromAvailabilityList() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-26", "2026-12-28", 2)).andExpect(status().isCreated());

        mockMvc.perform(get("/hotels/{hotelId}/rooms", AVENIDA)
                        .param("checkIn", "2026-12-26").param("checkOut", "2026-12-28"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + DOUBLE_DELUXE + "')]").isEmpty());
    }

    @Test
    void tooManyGuests_returns422() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-24", "2026-12-26", 3))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("GUESTS_EXCEED_CAPACITY"));
    }

    @Test
    void roomOfAnotherHotel_returns404() throws Exception {
        book(AVENIDA, THAMES_SINGLE, body("2026-12-24", "2026-12-26", 1))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_FOUND"));
    }

    @Test
    void unknownHotel_returns404() throws Exception {
        book("00000000-0000-4000-8000-000000000000", DOUBLE_DELUXE, body("2026-12-24", "2026-12-26", 1))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("HOTEL_NOT_FOUND"));
    }

    @Test
    void missingGuestDetails_returns400() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, """
                {"checkIn": "2026-12-24", "checkOut": "2026-12-26", "numGuests": 1}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void zeroGuests_returns400() throws Exception {
        book(AVENIDA, DOUBLE_DELUXE, body("2026-12-24", "2026-12-26", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
