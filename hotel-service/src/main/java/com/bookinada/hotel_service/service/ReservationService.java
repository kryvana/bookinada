package com.bookinada.hotel_service.service;

import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public Reservation getReservation(UUID id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException("Reservation " + id + " was not found"));
    }
}
