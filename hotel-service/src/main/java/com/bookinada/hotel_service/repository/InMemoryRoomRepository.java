package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Room;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.BERLIN_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_ALFAMA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_AVENIDA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LONDON_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LONDON_SECOND_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.PARIS_HOTEL;

@Repository
public class InMemoryRoomRepository implements RoomRepository {

    public static final UUID AVENIDA_DOUBLE_DELUXE = UUID.fromString("8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b"); // = OpenAPI example id
    public static final UUID AVENIDA_SINGLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000002");
    public static final UUID AVENIDA_FAMILY = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000003");
    public static final UUID THAMES_SINGLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000004");
    public static final UUID THAMES_DOUBLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000005");
    public static final UUID THAMES_FAMILY_SUITE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000006");
    public static final UUID CAMDEN_DOUBLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000007");
    public static final UUID CAMDEN_TWIN = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000008");
    public static final UUID LUMIERE_DOUBLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000009");
    public static final UUID LUMIERE_SUITE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000010");
    public static final UUID SPREE_SINGLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000011");
    public static final UUID SPREE_DOUBLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000012");
    public static final UUID ALFAMA_DOUBLE = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000013");

    // LinkedHashMap keeps insertion order, so room lists come back in a stable order on every run.
    private final Map<UUID, Room> rooms = new LinkedHashMap<>();

    public InMemoryRoomRepository() {
        add(AVENIDA_DOUBLE_DELUXE, LISBON_AVENIDA_HOTEL, "Double Deluxe", 2, "120.00");
        add(AVENIDA_SINGLE, LISBON_AVENIDA_HOTEL, "Single", 1, "80.00");
        add(AVENIDA_FAMILY, LISBON_AVENIDA_HOTEL, "Family Room", 4, "210.00");

        add(THAMES_SINGLE, LONDON_HOTEL, "Single", 1, "95.00");
        add(THAMES_DOUBLE, LONDON_HOTEL, "Double", 2, "150.00");
        add(THAMES_FAMILY_SUITE, LONDON_HOTEL, "Family Suite", 4, "280.00");

        add(CAMDEN_DOUBLE, LONDON_SECOND_HOTEL, "Double", 2, "110.00");
        add(CAMDEN_TWIN, LONDON_SECOND_HOTEL, "Twin", 2, "105.00");

        add(LUMIERE_DOUBLE, PARIS_HOTEL, "Double", 2, "170.00");
        add(LUMIERE_SUITE, PARIS_HOTEL, "Junior Suite", 3, "260.00");

        add(SPREE_SINGLE, BERLIN_HOTEL, "Single", 1, "70.00");
        add(SPREE_DOUBLE, BERLIN_HOTEL, "Double", 2, "115.00");

        add(ALFAMA_DOUBLE, LISBON_ALFAMA_HOTEL, "Double", 2, "90.00");
    }

    private void add(UUID id, UUID hotelId, String type, int capacity, String pricePerNight) {
        rooms.put(id, new Room(id, hotelId, type, capacity, new BigDecimal(pricePerNight)));
    }

    @Override
    public Optional<Room> findById(UUID id) {
        return Optional.ofNullable(rooms.get(id));
    }

    @Override
    public List<Room> findByHotelId(UUID hotelId) {
        return rooms.values().stream().filter(room -> room.getHotelId().equals(hotelId)).toList();
    }

    @Override
    public List<Room> findByHotelIdsAndCapacity(Collection<UUID> hotelIds, int numGuests) {
        return rooms.values().stream()
                .filter(room -> hotelIds.contains(room.getHotelId()) && room.canAccommodate(numGuests))
                .toList();
    }
}
