package com.bookinada.hotel_service.domain.exceptions;

public abstract class DomainException extends RuntimeException {
    private final String code;
    protected DomainException(String code, String message) {
        super(message);
        this.code = code;
    }
    public String getCode() { return code; }
}

