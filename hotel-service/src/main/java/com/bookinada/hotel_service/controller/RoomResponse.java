package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.Room;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record RoomResponse(UUID id, UUID hotelId, String type, int capacity, BigDecimal pricePerNight) {
    static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getHotelId(), room.getType(), room.getCapacity(), room.getPricePerNight());
    }
}
