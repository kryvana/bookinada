package com.bookinada.hotel_service.controller_test;

import com.bookinada.hotel_service.controller.HotelController;
import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.exceptions.DomainException;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer test: starts only Spring MVC (DispatcherServlet, JSON conversion, HotelController),
 * no Tomcat and no real service. MockMvc paths do not include the /api context path.
 */
@WebMvcTest(HotelController.class)
class HotelControllerTest {

    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HotelService hotelService;

    @Test
    void getHotel_existingHotel_returns200WithContractFields() throws Exception {
        when(hotelService.getHotel(HOTEL_ID)).thenReturn(new Hotel(HOTEL_ID, "Hotel Avenida", "Lisbon"));

        mockMvc.perform(get("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(HOTEL_ID.toString()))
                .andExpect(jsonPath("$.name").value("Hotel Avenida"))
                .andExpect(jsonPath("$.location").value("Lisbon"));
    }

    @Test
    void getHotel_unknownHotel_returns404WithContractErrorBody() throws Exception {
        when(hotelService.getHotel(HOTEL_ID))
                .thenThrow(new HotelNotFoundException("Hotel " + HOTEL_ID + " was not found"));

        mockMvc.perform(get("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("HOTEL_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Hotel " + HOTEL_ID + " was not found"));
    }

    @Test
    void getHotel_malformedId_returns400WithContractErrorBody() throws Exception {
        mockMvc.perform(get("/hotels/{hotelId}", "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Invalid value 'banana' for parameter 'hotelId'"));
    }

    @Test
    void unmappedDomainExceptionCode_returns500WithGenericBody() throws Exception {
        when(hotelService.getHotel(HOTEL_ID))
                .thenThrow(new DomainException("SOMETHING_NEW", "internal detail") {});

        mockMvc.perform(get("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."));
    }

    @Test
    void unexpectedException_returns500WithGenericBody() throws Exception {
        when(hotelService.getHotel(HOTEL_ID)).thenThrow(new IllegalStateException("internal detail"));

        mockMvc.perform(get("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."));
    }

    // Spring's own exceptions (unknown path, wrong HTTP method) must keep their status codes,
    // even though the catch-all @ExceptionHandler(Exception.class) also matches them.
    @Test
    void unknownPath_returns404NotInternalError() throws Exception {
        mockMvc.perform(get("/does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unsupportedHttpMethod_returns405NotInternalError() throws Exception {
        mockMvc.perform(delete("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isMethodNotAllowed());
    }

    // ---------- GET /hotels (searchHotels) ----------

    private static final String SEARCH_URL = "/hotels";

    @Test
    void searchHotels_allParams_returns200WithMatchingHotels() throws Exception {
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        when(hotelService.getAvailableHotels("Lisbon", stay, 2))
                .thenReturn(List.of(new Hotel(HOTEL_ID, "Hotel Avenida", "Lisbon")));

        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "Lisbon")
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(HOTEL_ID.toString()))
                .andExpect(jsonPath("$[0].name").value("Hotel Avenida"))
                .andExpect(jsonPath("$[0].location").value("Lisbon"));

        verify(hotelService).getAvailableHotels("Lisbon", stay, 2);
    }

    @Test
    void searchHotels_locationWithSurroundingSpaces_isTrimmedBeforeSearching() throws Exception {
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        when(hotelService.getAvailableHotels("Lisbon", stay, 2)).thenReturn(List.of());

        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "  Lisbon ")
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "2"))
                .andExpect(status().isOk());

        verify(hotelService).getAvailableHotels("Lisbon", stay, 2);
    }

    @Test
    void searchHotels_noMatch_returns200EmptyArray() throws Exception {
        when(hotelService.getAvailableHotels(any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "Atlantis")
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void searchHotels_missingLocation_returns400WithContractErrorBody() throws Exception {
        // All four parameters are required by the contract; the error body must be {code, message}.
        mockMvc.perform(get(SEARCH_URL)
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Missing required parameter 'location'"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void searchHotels_missingNumGuests_returns400WithContractErrorBody() throws Exception {
        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "Lisbon")
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void searchHotels_zeroGuests_returns400InvalidRequest() throws Exception {
        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "Lisbon")
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void searchHotels_checkOutNotAfterCheckIn_returns422InvalidDates() throws Exception {
        mockMvc.perform(get(SEARCH_URL)
                        .param("location", "Lisbon")
                        .param("checkIn", "2026-12-23")
                        .param("checkOut", "2026-12-20")
                        .param("numGuests", "2"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_DATES"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void searchHotels_doesNotBreakGetHotelById() throws Exception {
        // Both endpoints share the /hotels prefix; GET /hotels/{id} must still reach getHotel.
        when(hotelService.getHotel(HOTEL_ID)).thenReturn(new Hotel(HOTEL_ID, "Hotel Avenida", "Lisbon"));

        mockMvc.perform(get("/hotels/{hotelId}", HOTEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(HOTEL_ID.toString()));
    }
}
