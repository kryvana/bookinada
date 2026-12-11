package com.bookinada.flight_service.controller;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.domain.FlightReservation;

import com.bookinada.flight_service.dto.FlightReservationRequest;

import com.bookinada.flight_service.service.FlightService;
import com.bookinada.flight_service.service.ReservationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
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
            @RequestParam("origin")
            @Pattern(regexp = "[a-zA-Z]{3}", message = "origin must be a three-letter airport code")
            String origin,
            @RequestParam("destination")
            @Pattern(regexp = "[a-zA-Z]{3}", message = "destination must be a three-letter airport code")
            String destination,
            @RequestParam("departureDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate departureDate,
            @RequestParam("numPassengers")
            @Min(value = 1, message = "numPassengers must be at least 1")
            int numPassengers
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
            @RequestBody @Valid FlightReservationRequest request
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