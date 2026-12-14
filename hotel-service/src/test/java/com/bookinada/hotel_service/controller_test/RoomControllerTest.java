package com.bookinada.hotel_service.controller_test;

import com.bookinada.hotel_service.controller.RoomController;
import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Web-layer tests for RoomController (no Tomcat, HotelService is a Mockito mock). */
@WebMvcTest(RoomController.class)
class RoomControllerTest {

    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");
    private static final UUID ROOM_ID = UUID.fromString("8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b");
    private static final String ROOMS_URL = "/hotels/{hotelId}/rooms";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HotelService hotelService;

    private static Room doubleDeluxe() {
        return new Room(ROOM_ID, HOTEL_ID, "Double Deluxe", 2, new BigDecimal("120.00"));
    }

    // ---------- GET /hotels/{hotelId}/rooms/{roomId} (moved from HotelControllerTest) ----------

    @Test
    void getRoom_existingRoom_returns200WithContractFields() throws Exception {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(doubleDeluxe());

        mockMvc.perform(get("/hotels/{hotelId}/rooms/{roomId}", HOTEL_ID, ROOM_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ROOM_ID.toString()))
                .andExpect(jsonPath("$.hotelId").value(HOTEL_ID.toString()))
                .andExpect(jsonPath("$.type").value("Double Deluxe"))
                .andExpect(jsonPath("$.capacity").value(2))
                .andExpect(jsonPath("$.pricePerNight").value(120.00));
    }

    @Test
    void getRoom_unknownRoom_returns404RoomNotFound() throws Exception {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID))
                .thenThrow(new RoomNotFoundException("Room " + ROOM_ID + " was not found in hotel " + HOTEL_ID));

        mockMvc.perform(get("/hotels/{hotelId}/rooms/{roomId}", HOTEL_ID, ROOM_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ROOM_NOT_FOUND"));
    }

    @Test
    void getRoom_unknownHotel_returns404HotelNotFound() throws Exception {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID))
                .thenThrow(new HotelNotFoundException("Hotel " + HOTEL_ID + " was not found"));

        mockMvc.perform(get("/hotels/{hotelId}/rooms/{roomId}", HOTEL_ID, ROOM_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("HOTEL_NOT_FOUND"));
    }

    @Test
    void getRoom_malformedRoomId_returns400NamingRoomId() throws Exception {
        mockMvc.perform(get("/hotels/{hotelId}/rooms/{roomId}", HOTEL_ID, "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Invalid value 'banana' for parameter 'roomId'"));
    }

    // ---------- GET /hotels/{hotelId}/rooms ----------

    @Test
    void getRooms_noQueryParams_callsServiceWithoutFiltersAndReturnsArray() throws Exception {
        when(hotelService.getRooms(HOTEL_ID, null, null)).thenReturn(List.of(doubleDeluxe()));

        mockMvc.perform(get(ROOMS_URL, HOTEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ROOM_ID.toString()))
                .andExpect(jsonPath("$[0].pricePerNight").value(120.00));
    }

    @Test
    void getRooms_allFilters_passesStayAndNumGuestsToService() throws Exception {
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        when(hotelService.getRooms(HOTEL_ID, stay, 2)).thenReturn(List.of(doubleDeluxe()));

        // Parameter names must match the contract exactly: checkIn, checkOut, numGuests.
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID)
                        .param("checkIn", "2026-12-20")
                        .param("checkOut", "2026-12-23")
                        .param("numGuests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(hotelService).getRooms(HOTEL_ID, stay, 2);
    }

    @Test
    void getRooms_onlyNumGuests_passesNoStay() throws Exception {
        when(hotelService.getRooms(HOTEL_ID, null, 3)).thenReturn(List.of());

        mockMvc.perform(get(ROOMS_URL, HOTEL_ID).param("numGuests", "3"))
                .andExpect(status().isOk());

        verify(hotelService).getRooms(HOTEL_ID, null, 3);
    }

    @Test
    void getRooms_noMatch_returns200EmptyArray() throws Exception {
        when(hotelService.getRooms(HOTEL_ID, null, null)).thenReturn(List.of());

        mockMvc.perform(get(ROOMS_URL, HOTEL_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getRooms_onlyCheckIn_returns400InvalidRequest() throws Exception {
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID).param("checkIn", "2026-12-20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void getRooms_onlyCheckOut_returns400InvalidRequest() throws Exception {
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID).param("checkOut", "2026-12-23"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void getRooms_checkOutNotAfterCheckIn_returns422InvalidDates() throws Exception {
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID)
                        .param("checkIn", "2026-12-23")
                        .param("checkOut", "2026-12-20"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_DATES"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void getRooms_zeroGuests_returns400InvalidRequest() throws Exception {
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID).param("numGuests", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));

        verifyNoInteractions(hotelService);
    }

    @Test
    void getRooms_malformedDate_returns400InvalidRequest() throws Exception {
        mockMvc.perform(get(ROOMS_URL, HOTEL_ID)
                        .param("checkIn", "2026-13-45")
                        .param("checkOut", "2026-12-23"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void getRooms_unknownHotel_returns404HotelNotFound() throws Exception {
        when(hotelService.getRooms(any(), any(), any()))
                .thenThrow(new HotelNotFoundException("Hotel " + HOTEL_ID + " was not found"));

        mockMvc.perform(get(ROOMS_URL, HOTEL_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("HOTEL_NOT_FOUND"));
    }
}
