package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import com.bookinada.hotel_service.service.HotelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
public class RoomController {

    private final HotelService hotelService;

    public RoomController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels/{hotelId}/rooms/{roomId}")
    public RoomResponse getRoom(@PathVariable UUID hotelId, @PathVariable UUID roomId) {
        return RoomResponse.from(hotelService.getRoom(hotelId, roomId));
    }

    @GetMapping("/hotels/{hotelId}/rooms")
    public List<RoomResponse> getRooms(@PathVariable UUID hotelId,
                                       @RequestParam(required = false) LocalDate checkIn,
                                       @RequestParam(required = false) LocalDate checkOut,
                                       @RequestParam(required = false) Integer numGuests) {
        DateRange stay = DateRange.toStay(checkIn, checkOut);
        if (numGuests != null && numGuests < 1) {
            throw new InvalidRequestException("Number of guests must be greater than 0");
        }
        return hotelService.getRooms(hotelId, stay, numGuests).stream()
                .map(RoomResponse::from)
                .toList();
    }
}
