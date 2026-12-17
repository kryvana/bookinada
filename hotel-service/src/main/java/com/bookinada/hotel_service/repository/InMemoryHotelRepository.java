package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Hotel;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InMemoryHotelRepository implements HotelRepository {

    public static final UUID LONDON_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000001");
    public static final UUID PARIS_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000002");
    public static final UUID BERLIN_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000003");
    public static final UUID LONDON_SECOND_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000004");
    public static final UUID LISBON_AVENIDA_HOTEL = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23"); // = OpenAPI example id
    public static final UUID LISBON_ALFAMA_HOTEL = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000005");

    // LinkedHashMap keeps insertion order, so search results come back in a stable order on every run.
    private final Map<UUID, Hotel> hotels = new LinkedHashMap<>();

    public InMemoryHotelRepository() {
        add(new Hotel(LONDON_HOTEL, "The Thames View", "London"));
        add(new Hotel(LONDON_SECOND_HOTEL, "Camden Lodge", "London"));
        add(new Hotel(PARIS_HOTEL, "Hôtel Lumière", "Paris"));
        add(new Hotel(BERLIN_HOTEL, "Spree Residenz", "Berlin"));
        add(new Hotel(LISBON_AVENIDA_HOTEL, "Hotel Avenida", "Lisbon"));
        add(new Hotel(LISBON_ALFAMA_HOTEL, "Alfama Guesthouse", "Lisbon"));
    }

    private void add(Hotel hotel) {
        hotels.put(hotel.getId(), hotel);
    }

    @Override
    public Optional<Hotel> findById(UUID id) {
        return Optional.ofNullable(hotels.get(id));
    }

    @Override
    public List<Hotel> findAll() {
        return hotels.values().stream().toList();
    }

    @Override
    public List<Hotel> findByLocation(String location) {
        return hotels.values().stream().filter(hotel -> hotel.getLocation().equalsIgnoreCase(location)).toList();
    }
}
