package com.bookinada.hotel_service.domain;

import com.bookinada.hotel_service.domain.exceptions.InvalidDateRangeException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {

    public DateRange {
        if (checkIn == null) {
            throw new InvalidRequestException("Check-in date must be set");
        }
        if (checkOut == null) {
            throw new InvalidRequestException("Check-out date must be set");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidDateRangeException("Check-out date must be after check-in date");
        }
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
    }
}
