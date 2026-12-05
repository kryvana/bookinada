package com.bookinada.hotel_service.domain.exceptions;

public class CapacityExceededException extends DomainException {
    public CapacityExceededException(String message) {
        super("GUESTS_EXCEED_CAPACITY", message);
    }
}
