package com.bookinada.hotel_service.domain;

public class Hotel {

    private final String id;
    private final String name;
    private final String location;

    public Hotel(String id, String name, String location) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Hotel ID must not be blank");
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

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

}
