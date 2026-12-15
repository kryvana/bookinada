package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.RoomAvailability;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import com.bookinada.hotel_service.repository.ReservationRepository;
import com.bookinada.hotel_service.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public HotelService(HotelRepository hotelRepository, RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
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

    public List<Room> getRooms(UUID hotelId, DateRange stay, Integer numGuests) {
        getHotel(hotelId); // check if hotel exists

        List<Reservation> reservations = stay == null ? List.of() : reservationRepository.findByHotelId(hotelId);

        return roomRepository.findByHotelId(hotelId).stream()
                .filter(room -> numGuests == null || room.canAccommodate(numGuests))
                .filter(room -> stay == null || RoomAvailability.isFree(room, stay, reservations))
                .toList();
    }

    public List<Hotel> getAvailableHotels(String location, DateRange stay, Integer numGuests) {
        List<Hotel> hotels = hotelRepository.findByLocation(location.trim());
        List<UUID> hotelIds = hotels.stream().map(Hotel::getId).toList();

        List<Room> rooms = roomRepository.findByHotelIdsAndCapacity(hotelIds, numGuests);
        List<UUID> roomIds = rooms.stream().map(Room::getId).toList();

        Set<UUID> overlappingRoomIds = reservationRepository.findOverlapping(roomIds, stay).stream()
                .map(Reservation::getRoomId)
                .collect(Collectors.toSet());

        Set<UUID> hotelIdsWithFreeRoom = rooms.stream()
                .filter(room -> !overlappingRoomIds.contains(room.getId()))
                .map(Room::getHotelId)
                .collect(Collectors.toSet());

        return hotels.stream()
                .filter(hotel -> hotelIdsWithFreeRoom.contains(hotel.getId()))
                .toList();
    }
}
