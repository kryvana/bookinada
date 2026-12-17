package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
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

        List<Room> candidates = roomRepository.findByHotelId(hotelId).stream()
                .filter(room -> numGuests == null || room.canAccommodate(numGuests))
                .toList();
        if (stay == null) {
            return candidates;
        }

        // Same availability question as search and booking: ask the repository for overlapping reservations.
        Set<UUID> bookedRoomIds = bookedRoomIds(candidates, stay);
        return candidates.stream()
                .filter(room -> !bookedRoomIds.contains(room.getId()))
                .toList();
    }

    public List<Hotel> getAvailableHotels(String location, DateRange stay, Integer numGuests) {
        List<Hotel> hotels = hotelRepository.findByLocation(location.trim());
        List<UUID> hotelIds = hotels.stream().map(Hotel::getId).toList();

        List<Room> rooms = roomRepository.findByHotelIdsAndCapacity(hotelIds, numGuests);
        Set<UUID> overlappingRoomIds = bookedRoomIds(rooms, stay);

        Set<UUID> hotelIdsWithFreeRoom = rooms.stream()
                .filter(room -> !overlappingRoomIds.contains(room.getId()))
                .map(Room::getHotelId)
                .collect(Collectors.toSet());

        return hotels.stream()
                .filter(hotel -> hotelIdsWithFreeRoom.contains(hotel.getId()))
                .toList();
    }

    /** Ids of those rooms that have a reservation overlapping the stay: one repository query for all rooms. */
    private Set<UUID> bookedRoomIds(List<Room> rooms, DateRange stay) {
        List<UUID> roomIds = rooms.stream().map(Room::getId).toList();
        return reservationRepository.findOverlapping(roomIds, stay).stream()
                .map(Reservation::getRoomId)
                .collect(Collectors.toSet());
    }
}
