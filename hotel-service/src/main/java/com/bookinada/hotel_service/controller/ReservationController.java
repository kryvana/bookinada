package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.service.ReservationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations/{reservationId}")
    public ReservationResponse getReservation(@PathVariable UUID reservationId) {
        return ReservationResponse.from(reservationService.getReservation(reservationId));
    }
}
