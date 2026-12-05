package com.bookinada.hotel_service.domain;

import java.time.LocalDate;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {

    public DateRange {
        if (checkIn == null) {
            throw new IllegalArgumentException("Check-in date must not be blank");
        }
        if (checkOut == null) {
            throw new IllegalArgumentException("Check-out date must not be blank");
        }
        if (checkOut.isBefore(checkIn)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
    }

    public long nights() {
        return java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && checkOut.isBefore(other.checkIn);
    }
}
