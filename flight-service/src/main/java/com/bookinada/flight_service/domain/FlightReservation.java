package com.bookinada.flight_service.domain;

import java.math.BigDecimal;
import java.util.List;

public record FlightReservation(
        String reservationId,
        String flightId,
        List<ReservedPassenger> passengers,
        BigDecimal totalPrice
) {
    public FlightReservation {
        passengers = List.copyOf(passengers);
    }
}