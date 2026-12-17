package com.bookinada.hotel_service.repository_test;

import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.repository.InMemoryHotelRepository;
import com.bookinada.hotel_service.repository.InMemoryRoomRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.*;
import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.*;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRoomRepositoryTest {

    private final InMemoryRoomRepository rooms = new InMemoryRoomRepository();

    @Test
    void findById_knownId_returnsRoomWithThatId() {
        Optional<Room> result = rooms.findById(AVENIDA_DOUBLE_DELUXE);

        assertTrue(result.isPresent());
        Room room = result.get();
        assertEquals(AVENIDA_DOUBLE_DELUXE, room.getId());
        assertEquals(LISBON_AVENIDA_HOTEL, room.getHotelId());
        assertEquals("Double Deluxe", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(0, new BigDecimal("120.00").compareTo(room.getPricePerNight()));
    }

    @Test
    void findById_unknownId_isEmpty() {
        assertTrue(rooms.findById(UUID.randomUUID()).isEmpty());
    }

    /** Guards the sample data: every public room id constant is stored and points to an existing hotel. */
    @Test
    void sampleData_everyRoomConstantExistsAndBelongsToAnExistingHotel() throws IllegalAccessException {
        InMemoryHotelRepository hotels = new InMemoryHotelRepository();

        List<UUID> roomIds = publicUuidConstants(InMemoryRoomRepository.class);
        assertFalse(roomIds.isEmpty());

        for (UUID roomId : roomIds) {
            Room room = rooms.findById(roomId).orElseThrow(() -> new AssertionError("Room constant not stored: " + roomId));
            assertTrue(hotels.findById(room.getHotelId()).isPresent(), "Room " + roomId + " points to unknown hotel");
        }
    }

    private static List<UUID> publicUuidConstants(Class<?> type) throws IllegalAccessException {
        List<Field> fields = Arrays.stream(type.getFields())
                .filter(f -> f.getType() == UUID.class && Modifier.isStatic(f.getModifiers()))
                .toList();
        UUID[] ids = new UUID[fields.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = (UUID) fields.get(i).get(null);
        }
        return List.of(ids);
    }

    @Test
    void findByHotel_returnsExactlyThatHotelsRooms() {
        List<UUID> ids = rooms.findByHotelId(LISBON_AVENIDA_HOTEL).stream().map(Room::getId).toList();

        assertEquals(3, ids.size());
        assertTrue(ids.containsAll(List.of(AVENIDA_DOUBLE_DELUXE, AVENIDA_SINGLE, AVENIDA_FAMILY)));
    }

    @Test
    void findByHotel_unknownHotel_isEmpty() {
        assertTrue(rooms.findByHotelId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findByHotelIdsAndCapacity_returnsFittingRoomsOfAllGivenHotelsOnly() {
        List<UUID> ids = rooms.findByHotelIdsAndCapacity(List.of(LISBON_AVENIDA_HOTEL, LISBON_ALFAMA_HOTEL), 2)
                .stream().map(Room::getId).toList();

        // Avenida Single (1) is too small; London rooms are not asked for.
        assertEquals(3, ids.size());
        assertTrue(ids.containsAll(List.of(AVENIDA_DOUBLE_DELUXE, AVENIDA_FAMILY, ALFAMA_DOUBLE)));
    }

    @Test
    void findByHotelIdsAndCapacity_noHotels_isEmpty() {
        assertTrue(rooms.findByHotelIdsAndCapacity(List.of(), 1).isEmpty());
    }

    @Test
    void findByHotelId_returnsRoomsInStableInsertionOrder() {
        List<UUID> ids = rooms.findByHotelId(LISBON_AVENIDA_HOTEL).stream().map(Room::getId).toList();

        assertEquals(List.of(AVENIDA_DOUBLE_DELUXE, AVENIDA_SINGLE, AVENIDA_FAMILY), ids);
    }
}
