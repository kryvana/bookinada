package com.bookinada.flight_service.controller;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.domain.FlightReservation;

import com.bookinada.flight_service.dto.FlightReservationRequest;

import com.bookinada.flight_service.service.FlightService;
import com.bookinada.flight_service.service.ReservationService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;
    private final ReservationService reservationService;

    public FlightController(
            FlightService flightService,
            ReservationService reservationService
    ) {
        this.flightService = flightService;
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<Flight> searchFlights(
            @RequestParam("origin") String origin,
            @RequestParam("destination") String destination,
            @RequestParam("departureDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate departureDate,
            @RequestParam("numPassengers") int numPassengers
    ) {
        return flightService.searchFlights(
                origin,
                destination,
                departureDate,
                numPassengers
        );
    }

    @GetMapping("/{flightId}")
    public Flight getFlightDetails(
            @PathVariable("flightId") String flightId
    ) {
        return flightService.getFlightById(flightId);
    }

    @PostMapping("/{flightId}/reservations")
    public ResponseEntity<FlightReservation> createFlightReservation(
            @PathVariable("flightId") String flightId,
            @RequestBody FlightReservationRequest request
    ) {
        FlightReservation reservation =
                reservationService.createReservation(
                        flightId,
                        request
                );

        URI location = URI.create(
                "/api/flights/" + flightId
                + "/reservations/"
                + reservation.reservationId()
        );

        return ResponseEntity
                .created(location)
                .body(reservation);
    }
}