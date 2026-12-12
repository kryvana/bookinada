package com.bookinada.hotel_service.repository_test;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.repository.InMemoryHotelRepository;
import org.junit.jupiter.api.Test;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LONDON_HOTEL;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryHotelRepositoryTest {

    private final InMemoryHotelRepository repository = new InMemoryHotelRepository();

    @Test
    void findById_knownId_returnsHotelWithThatId() {
        Optional<Hotel> result = repository.findById(LONDON_HOTEL);

        assertTrue(result.isPresent());
        assertEquals(LONDON_HOTEL, result.get().getId());
        assertEquals("London", result.get().getLocation());
    }

    @Test
    void findById_unknownId_isEmpty() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findById_null_isEmpty() {
        assertTrue(repository.findById(null).isEmpty());
    }
}
