package com.bookinada.flight_service.domain;

public record ReservedPassenger(
        int passengerId,
        String firstName,
        String lastName,
        String seat
) {
}