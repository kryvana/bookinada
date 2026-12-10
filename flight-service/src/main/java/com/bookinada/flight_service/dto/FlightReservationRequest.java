package com.bookinada.flight_service.dto;

import com.bookinada.flight_service.domain.Passenger;

import java.util.List;

public record FlightReservationRequest(
        List<Passenger> passengers
) {
}