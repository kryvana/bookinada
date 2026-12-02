package com.bookinada.flight_service.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import com.bookinada.flight_service.exception.InsufficientSeatsException;

public class Flight {

    private final String id;
    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final OffsetDateTime departureTime;
    private final OffsetDateTime arrivalTime;
    private final BigDecimal price;

    private final List<String> availableSeatNumbers;

    public Flight(
            String id,
            String flightNumber,
            String origin,
            String destination,
            OffsetDateTime departureTime,
            OffsetDateTime arrivalTime,
            BigDecimal price,
            List<String> availableSeatNumbers
    ) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.availableSeatNumbers =
                new ArrayList<>(availableSeatNumbers);
    }

    public String getId() {
        return id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public OffsetDateTime getDepartureTime() {
        return departureTime;
    }

    public OffsetDateTime getArrivalTime() {
        return arrivalTime;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public synchronized int getAvailableSeats() {
        return availableSeatNumbers.size();
    }

    public synchronized List<String> allocateSeats( int numberOfSeats ) {
        if (numberOfSeats <= 0) {
            throw new IllegalArgumentException(
                    "Number of seats must be positive."
            );
        }

        if (numberOfSeats > availableSeatNumbers.size()) {
            throw new InsufficientSeatsException(
                    "Only " + availableSeatNumbers.size()
                    + " seat(s) left on flight " + id + "."
            );
        }

        List<String> allocatedSeats = new ArrayList<>(
                availableSeatNumbers.subList(0, numberOfSeats)
        );

        availableSeatNumbers
                .subList(0, numberOfSeats)
                .clear();

        return allocatedSeats;
    }
}
