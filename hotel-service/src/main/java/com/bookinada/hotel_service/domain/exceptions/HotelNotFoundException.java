package com.bookinada.hotel_service.domain.exceptions;

public class HotelNotFoundException extends DomainException {
    public HotelNotFoundException(String message) {
        super("HOTEL_NOT_FOUND", message);
    }
}
