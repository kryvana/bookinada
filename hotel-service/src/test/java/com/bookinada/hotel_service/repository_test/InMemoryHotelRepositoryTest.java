package com.bookinada.hotel_service.repository_test;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.repository.InMemoryHotelRepository;
import org.junit.jupiter.api.Test;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_ALFAMA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_AVENIDA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LONDON_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LONDON_SECOND_HOTEL;

import java.util.List;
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

    @Test
    void findByLocation_returnsHotelsInStableInsertionOrder() {
        assertEquals(List.of(LONDON_HOTEL, LONDON_SECOND_HOTEL),
                repository.findByLocation("London").stream().map(Hotel::getId).toList());
        assertEquals(List.of(LISBON_AVENIDA_HOTEL, LISBON_ALFAMA_HOTEL),
                repository.findByLocation("Lisbon").stream().map(Hotel::getId).toList());
    }
}
