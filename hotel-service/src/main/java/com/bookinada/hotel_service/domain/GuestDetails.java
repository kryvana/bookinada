package com.bookinada.hotel_service.domain;

import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;

public record GuestDetails(String firstName, String lastName) {

    public GuestDetails {
        if (firstName == null || firstName.isBlank()) {
            throw new InvalidRequestException("First name must not be blank");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new InvalidRequestException("Last name must not be blank");
        }
        firstName = firstName.trim();
        lastName = lastName.trim();
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}
