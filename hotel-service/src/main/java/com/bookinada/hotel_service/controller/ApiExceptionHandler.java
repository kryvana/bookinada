package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.exceptions.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handle(DomainException ex) {
        HttpStatus status = switch (ex.getCode()) {
            case "INVALID_REQUEST"          -> HttpStatus.BAD_REQUEST;           // 400
            case "INVALID_DATES",
                 "GUESTS_EXCEED_CAPACITY"   -> HttpStatus.UNPROCESSABLE_CONTENT; // 422
            case "HOTEL_NOT_FOUND",
                 "ROOM_NOT_FOUND",
                 "RESERVATION_NOT_FOUND"    -> HttpStatus.NOT_FOUND;             // 404
            case "ROOM_UNAVAILABLE"         -> HttpStatus.CONFLICT;              // 409
            default                         -> HttpStatus.INTERNAL_SERVER_ERROR; // 500
        };

        if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
            log.error("Unmapped domain exception code {}", ex.getCode(), ex);
            return ResponseEntity.status(status)
                    .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred."));
        }
        return ResponseEntity.status(status).body(new ErrorResponse(ex.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REQUEST", message));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        String message = "Missing required parameter '" + ex.getParameterName() + "'";
        return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REQUEST", message));
    }

    /**
     * The request body could not be turned into a Java object
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof DomainException domainException) {
                return handle(domainException);
            }
        }
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("INVALID_REQUEST", "Request body is missing or not valid JSON for this endpoint"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpected(Exception ex) {
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            return ResponseEntity.status(springError.getStatusCode()).body(springError.getBody());
        }

        log.error("Unexpected exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred."));
    }
}
