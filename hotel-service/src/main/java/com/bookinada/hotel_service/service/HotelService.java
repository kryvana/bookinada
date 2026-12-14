package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import com.bookinada.hotel_service.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public HotelService(HotelRepository hotelRepository, RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    public Hotel getHotel(UUID id) {
        return hotelRepository.findById(id).orElseThrow(() -> new HotelNotFoundException("Hotel " + id + " was not found"));
    }

    public Room getRoom(UUID hotelId, UUID roomId) {
        getHotel(hotelId); // check if hotel exists

        return roomRepository.findById(roomId)
                .filter(room -> room.getHotelId().equals(hotelId))
                .orElseThrow(() -> new RoomNotFoundException("Room " + roomId + " was not found in hotel " + hotelId));
    }
}
