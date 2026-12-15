package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Hotel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HotelRepository {

    Optional<Hotel> findById(UUID id);

    List<Hotel> findAll();

    List<Hotel> findByLocation(String location);
}
