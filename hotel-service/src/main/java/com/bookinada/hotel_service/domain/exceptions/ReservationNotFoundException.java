package com.bookinada.hotel_service.domain.exceptions;

public class ReservationNotFoundException extends DomainException {
    public ReservationNotFoundException(String message) {
        super("RESERVATION_NOT_FOUND", message);
    }
}
