package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Hotel;

import java.util.Optional;
import java.util.UUID;

public interface HotelRepository {

    Optional<Hotel> findById(UUID id);
}
