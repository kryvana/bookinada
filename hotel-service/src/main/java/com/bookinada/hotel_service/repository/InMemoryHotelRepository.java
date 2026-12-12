package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Hotel;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InMemoryHotelRepository implements HotelRepository {

    public static final UUID LONDON_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000001");
    public static final UUID PARIS_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000002");
    public static final UUID BERLIN_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000003");

    private final Map<UUID, Hotel> hotels = new HashMap<>();

    public InMemoryHotelRepository() {
        add(new Hotel(LONDON_HOTEL, "Hotel 1", "London"));
        add(new Hotel(PARIS_HOTEL, "Hotel 2", "Paris"));
        add(new Hotel(BERLIN_HOTEL, "Hotel 3", "Berlin"));
    }

    private void add(Hotel hotel) {
        hotels.put(hotel.getId(), hotel);
    }

    @Override
    public Optional<Hotel> findById(UUID id) {
        return Optional.ofNullable(hotels.get(id));
    }
}
