package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.*;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomUnavailableException;
import com.bookinada.hotel_service.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final HotelService hotelService;

    public ReservationService(ReservationRepository reservationRepository, HotelService hotelService) {
        this.reservationRepository = reservationRepository;
        this.hotelService = hotelService;
    }

    public Reservation getReservation(UUID id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException("Reservation " + id + " was not found"));
    }

    private final ConcurrentHashMap<UUID, Object> roomLocks = new ConcurrentHashMap<>();

    public Reservation createReservation(UUID userId, UUID hotelId, UUID roomId, DateRange stay, GuestDetails guestDetails, int numberOfGuests) {
        Room room = hotelService.getRoom(hotelId, roomId);   // error handling, hotel found + room belongs

        synchronized (roomLocks.computeIfAbsent(roomId, id -> new Object())) {
            if (!RoomAvailability.isFree(room, stay, reservationRepository.findByRoomId(roomId))) {
                throw new RoomUnavailableException("Room " + roomId + " is not available for these dates");
            }

            Reservation newReservation = Reservation.create(UUID.randomUUID(), userId, room, stay, numberOfGuests, guestDetails);
            reservationRepository.save(newReservation);
            return newReservation;
        }
    }
}
