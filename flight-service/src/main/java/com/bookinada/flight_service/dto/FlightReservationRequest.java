package com.bookinada.flight_service.dto;

import com.bookinada.flight_service.domain.Passenger;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record FlightReservationRequest(
        @NotNull
        @NotEmpty
        List<@NotNull @Valid Passenger> passengers
) {
}