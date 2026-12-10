package com.bookinada.flight_service.repository;

import com.bookinada.flight_service.domain.FlightReservation;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ReservationRepository {

    private final Map<String, FlightReservation> reservations =
            new ConcurrentHashMap<>();

    public FlightReservation save(FlightReservation reservation) {
        reservations.put(
                reservation.reservationId(),
                reservation
        );

        return reservation;
    }

    public Optional<FlightReservation> findById(
            String reservationId
    ) {
        return Optional.ofNullable(
                reservations.get(reservationId)
        );
    }

    public List<FlightReservation> findAll() {
        return new ArrayList<>(reservations.values());
    }
}