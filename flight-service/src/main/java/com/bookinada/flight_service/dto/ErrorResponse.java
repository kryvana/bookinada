package com.bookinada.flight_service.dto;

public record ErrorResponse(
        String code,
        String message
) {
}