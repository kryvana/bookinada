package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import com.bookinada.hotel_service.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
public class ReservationController {

    // Placeholder until authentication exists.
    static final UUID DEMO_USER = UUID.fromString("9d8c7b6a-0000-4000-8000-000000000099");

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations/{reservationId}")
    public ReservationResponse getReservation(@PathVariable UUID reservationId) {
        return ReservationResponse.from(reservationService.getReservation(reservationId));
    }

    @PostMapping("/hotels/{hotelId}/rooms/{roomId}/reservations")
    public ResponseEntity<ReservationResponse> createReservation(@PathVariable UUID hotelId,
                                                                 @PathVariable UUID roomId,
                                                                 @RequestBody ReservationRequest request) {
        if (request.numGuests() == null)
            throw new InvalidRequestException("numGuests is required");

        Reservation reservation = reservationService.createReservation(DEMO_USER, hotelId, roomId, new DateRange(request.checkIn(), request.checkOut()), request.guestDetails(), request.numGuests());
        URI location = URI.create("/api/reservations/" + reservation.getId());
        return ResponseEntity.created(location).body(ReservationResponse.from(reservation));
    }
}
