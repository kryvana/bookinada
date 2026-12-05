package com.bookinada.hotel_service.domain.exceptions;

public class RoomNotFoundException extends DomainException {
    public RoomNotFoundException(String message) {
        super("ROOM_NOT_FOUND", message);
    }
}
