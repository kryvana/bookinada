package com.bookinada.hotel_service.domain.exceptions;

public class InvalidDateRangeException extends DomainException {
    public InvalidDateRangeException(String message) {
        super("INVALID_DATES", message);
    }
}
