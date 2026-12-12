package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.Hotel;

import java.util.UUID;

public record HotelResponse(UUID id, String name, String location) {
    static HotelResponse from(Hotel hotel) {
        return new HotelResponse(hotel.getId(), hotel.getName(), hotel.getLocation());
    }
}
