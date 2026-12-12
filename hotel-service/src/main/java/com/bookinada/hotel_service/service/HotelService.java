package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public Hotel getHotel(UUID id) {
        return hotelRepository.findById(id).orElseThrow(() -> new HotelNotFoundException("Hotel " + id + " was not found"));
    }
}
