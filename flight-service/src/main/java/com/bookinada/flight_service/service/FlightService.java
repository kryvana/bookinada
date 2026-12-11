package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.repository.FlightRepository;
import com.bookinada.flight_service.exception.FlightNotFoundException;
import com.bookinada.flight_service.exception.InvalidRequestException;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<Flight> searchFlights(
            String origin,
            String destination,
            LocalDate departureDate,
            int numPassengers
    ) {
        if (origin.equalsIgnoreCase(destination)) {
            throw new InvalidRequestException(
                    "Origin and destination must be different."
            );
        }
       /* validateSearchParameters(
                origin,
                destination,
                departureDate,
                numPassengers
        );*/

        return flightRepository.findAll()
                .stream()
                .filter(flight ->
                        flight.getOrigin()
                                .equalsIgnoreCase(origin))
                .filter(flight ->
                        flight.getDestination()
                                .equalsIgnoreCase(destination))
                .filter(flight ->
                        flight.getDepartureTime()
                                .toLocalDate()
                                .equals(departureDate))
                .filter(flight ->
                        flight.getAvailableSeats() >= numPassengers)
                .sorted(Comparator.comparing(Flight::getId))
                .toList();
    }

    public Flight getFlightById(String flightId) {
        return flightRepository.findById(flightId)
                .orElseThrow(() ->
                        new FlightNotFoundException(
                                "Flight not found: " + flightId
                        )
                );
    }

    /*private void validateSearchParameters(
            String origin,
            String destination,
            LocalDate departureDate,
            int numPassengers
    ) {
        if (origin == null || !origin.matches("[a-zA-Z]{3}")) {
            throw new InvalidRequestException(
                    "Origin must be a three-letter airport code."
            );
        }

        if (destination == null
                || !destination.matches("[a-zA-Z]{3}")) {
            throw new InvalidRequestException(
                    "Destination must be a three-letter airport code."
            );
        }

        if (origin.equalsIgnoreCase(destination)) {
            throw new InvalidRequestException(
                    "Origin and destination must be different."
            );
        }

        if (departureDate == null) {
            throw new InvalidRequestException(
                    "Departure date is required."
            );
        }

        if (numPassengers < 1) {
            throw new InvalidRequestException(
                    "Number of passengers must be at least 1."
            );
        }
    }*/
}