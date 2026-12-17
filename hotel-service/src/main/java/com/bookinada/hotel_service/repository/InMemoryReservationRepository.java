package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Reservation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

    // ConcurrentHashMap runs on parallel threads and stays consistent under parallel reads/writes
    // TODO: Prevent double bookings
    private final Map<UUID, Reservation> reservations = new ConcurrentHashMap<>();

    @Override
    public void save(Reservation reservation) {
        reservations.put(reservation.getId(), reservation);
    }

    @Override
    public Optional<Reservation> findById(UUID reservationId) {
        return Optional.ofNullable(reservations.get(reservationId));
    }

    @Override
    public List<Reservation> findByHotelId(UUID hotelId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getHotelId().equals(hotelId))
                .toList();
    }

    @Override
    public List<Reservation> findByRoomId(UUID roomId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getRoomId().equals(roomId))
                .toList();
    }

    @Override
    public List<Reservation> findOverlapping(List<UUID> roomIds, DateRange stay) {
        return reservations.values().stream()
                .filter(reservation -> roomIds.contains(reservation.getRoomId()) && reservation.overlaps(stay))
                .toList();
    }
}
