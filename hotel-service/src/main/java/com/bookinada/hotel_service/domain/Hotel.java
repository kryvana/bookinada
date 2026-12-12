package com.bookinada.hotel_service.domain;

import java.util.UUID;

public class Hotel {

    private final UUID id;
    private final String name;
    private final String location;

    public Hotel(UUID id, String name, String location) {
        if (id == null) {
            throw new IllegalArgumentException("Hotel ID must not be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Hotel name must not be blank");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Hotel location must not be blank");
        }

        this.id = id;
        this.name = name;
        this.location = location;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Hotel other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

}
