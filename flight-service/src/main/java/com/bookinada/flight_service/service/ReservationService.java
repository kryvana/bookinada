package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.domain.Passenger;
import com.bookinada.flight_service.domain.ReservedPassenger;
import com.bookinada.flight_service.domain.FlightReservation;

import com.bookinada.flight_service.dto.FlightReservationRequest;

import com.bookinada.flight_service.exception.BadRequestException;
import com.bookinada.flight_service.exception.InvalidRequestException;

import com.bookinada.flight_service.repository.ReservationRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ReservationService {

    private final FlightService flightService;
    private final ReservationRepository reservationRepository;

    private final AtomicInteger passengerIdCounter =
            new AtomicInteger(1);

    public ReservationService(
            FlightService flightService,
            ReservationRepository reservationRepository
    ) {
        this.flightService = flightService;
        this.reservationRepository = reservationRepository;
    }

    public FlightReservation createReservation(
            String flightId,
            FlightReservationRequest request
    ) {
        //validateReservationRequest(request);

        Flight flight = flightService.getFlightById(flightId);

        List<Passenger> passengers = request.passengers();
        int numberOfSeats = passengers.size();

        // Check availability and allocate seats atomically
        List<String> allocatedSeats =
                flight.allocateSeats(numberOfSeats);

        // Create reserved passengers with assigned seats
        List<ReservedPassenger> reservedPassengers =
                new ArrayList<>();

        for (int i = 0; i < numberOfSeats; i++) {
            Passenger passenger = passengers.get(i);

            reservedPassengers.add(
                    new ReservedPassenger(
                            passengerIdCounter.getAndIncrement(),
                            passenger.firstName(),
                            passenger.lastName(),
                            allocatedSeats.get(i)
                    )
            );
        }

        // Calculate total reservation price
        BigDecimal totalPrice = flight.getPrice()
                .multiply(BigDecimal.valueOf(numberOfSeats));

        // Generate a unique reservation ID
        String reservationId = "RE-" + UUID.randomUUID();

        FlightReservation reservation = new FlightReservation(
                reservationId,
                flightId,
                reservedPassengers,
                totalPrice
        );

        // Store and return the reservation
        return reservationRepository.save(reservation);
    }

    /*private void validateReservationRequest(
            FlightReservationRequest request
    ) {
        if (request == null || request.passengers() == null) {
            throw new BadRequestException(
                    "Passengers are required."
            );
        }

        if (request.passengers().isEmpty()) {
            throw new InvalidRequestException(
                    "At least one passenger is required."
            );
        }

        for (Passenger passenger : request.passengers()) {

            if (passenger == null) {
                throw new BadRequestException(
                        "Passenger data is required."
                );
            }

            if (passenger.firstName() == null
                    || passenger.lastName() == null) {
                throw new BadRequestException(
                        "First name and last name are required."
                );
            }

            if (passenger.firstName().isBlank()
                    || passenger.lastName().isBlank()) {
                throw new InvalidRequestException(
                        "Passenger names cannot be blank."
                );
            }
        }
    }*/
}