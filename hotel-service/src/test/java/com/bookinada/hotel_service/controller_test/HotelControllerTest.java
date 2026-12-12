package com.bookinada.hotel_service.controller_test;

import com.bookinada.hotel_service.controller.HotelController;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.exceptions.DomainException;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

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
}
