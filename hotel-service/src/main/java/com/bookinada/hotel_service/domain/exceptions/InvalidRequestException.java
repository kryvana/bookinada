package com.bookinada.hotel_service.domain.exceptions;

public class InvalidRequestException extends DomainException {
    public InvalidRequestException(String message) {
        super("INVALID_REQUEST", message);
    }
}
