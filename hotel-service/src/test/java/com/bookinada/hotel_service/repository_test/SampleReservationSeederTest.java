package com.bookinada.hotel_service.repository_test;

import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.repository.InMemoryReservationRepository;
import com.bookinada.hotel_service.repository.InMemoryRoomRepository;
import com.bookinada.hotel_service.repository.SampleReservationSeeder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_ALFAMA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_AVENIDA_HOTEL;
import static com.bookinada.hotel_service.repository.SampleReservationSeeder.*;
import static org.junit.jupiter.api.Assertions.*;

class SampleReservationSeederTest {

    @Test
    void run_seedsSampleReservationsIntoTheRepository() {
        // Arrange: wire the seeder by hand, the same way Spring does at startup
        InMemoryReservationRepository reservations = new InMemoryReservationRepository();
        SampleReservationSeeder seeder = new SampleReservationSeeder(new InMemoryRoomRepository(), reservations);

        // Act
        seeder.run(null);

        // Assert
        assertEquals(List.of(AVENIDA_DOUBLE_DELUXE_DEC_20_23),
                reservations.findByHotelId(LISBON_AVENIDA_HOTEL).stream().map(Reservation::getId).toList());
        assertEquals(List.of(ALFAMA_DOUBLE_DEC_20_22),
                reservations.findByHotelId(LISBON_ALFAMA_HOTEL).stream().map(Reservation::getId).toList());
    }
}
