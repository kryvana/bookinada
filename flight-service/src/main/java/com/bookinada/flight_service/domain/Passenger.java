package com.bookinada.flight_service.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record Passenger(
    @NotNull @NotBlank String firstName,
    @NotNull @NotBlank String lastName
) {
}