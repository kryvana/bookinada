package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.service.HotelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels/{hotelId}")
    public HotelResponse getHotel(@PathVariable UUID hotelId) {
        return HotelResponse.from(hotelService.getHotel(hotelId));
    }

    @GetMapping("/hotels/{hotelId}/rooms/{roomId}")
    public RoomResponse getRoom(@PathVariable UUID hotelId, @PathVariable UUID roomId) {
        return RoomResponse.from(hotelService.getRoom(hotelId, roomId));
    }

}