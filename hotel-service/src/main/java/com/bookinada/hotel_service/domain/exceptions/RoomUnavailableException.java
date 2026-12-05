package com.bookinada.hotel_service.domain.exceptions;

public class RoomUnavailableException extends DomainException {
    public RoomUnavailableException(String message) {
        super("ROOM_UNAVAILABLE", message);
    }
}
