package com.bookinada.hotel_service.domain;

import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Room {
    private final UUID id;
    private final UUID hotelId;
    private final String type;
    private final int capacity;
    private final BigDecimal pricePerNight;

    public Room(UUID id, UUID hotelId, String type, int capacity, BigDecimal pricePerNight) {
        if (id == null) {
            throw new IllegalArgumentException("Room ID must not be null");
        }
        if (hotelId == null) {
            throw new IllegalArgumentException("Hotel ID must not be null");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Room type must not be blank");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1");
        }
        if (pricePerNight == null || pricePerNight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price per night must be greater than 0");
        }

        this.id = id;
        this.hotelId = hotelId;
        this.type = type;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
    }

    public boolean canAccommodate(int numGuests) {
        if (numGuests < 1) {
            throw new InvalidRequestException("Number of guests must be greater than 0");
        }
        return numGuests <= capacity;
    }

    public BigDecimal priceFor(DateRange stay) {
        Objects.requireNonNull(stay);
        return pricePerNight.multiply(BigDecimal.valueOf(stay.nights()));
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Room other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public UUID getId() {
        return id;
    }

    public UUID getHotelId() {
        return hotelId;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }
}
