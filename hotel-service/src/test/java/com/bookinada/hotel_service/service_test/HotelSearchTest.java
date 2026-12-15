package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.repository.InMemoryHotelRepository;
import com.bookinada.hotel_service.repository.InMemoryReservationRepository;
import com.bookinada.hotel_service.repository.InMemoryRoomRepository;
import com.bookinada.hotel_service.repository.SampleReservationSeeder;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Hotel search against the real in-memory repositories and the sample reservations
 * (no mocks), so these tests do not depend on which repository methods the service calls.
 *
 * Sample data used here:
 *  - Hotel Avenida (Lisbon): Double Deluxe (2, booked 20-23 Dec), Single (1), Family Room (4)
 *  - Alfama Guesthouse (Lisbon): only a Double (2), booked 20-22 Dec
 *  - The Thames View (London): Single (1), Double (2, booked 24-27 Dec), Family Suite (4)
 *  - Camden Lodge (London): Double (2), Twin (2)
 */
class HotelSearchTest {

    private HotelService hotelService;

    @BeforeEach
    void setUp() {
        var hotels = new InMemoryHotelRepository();
        var rooms = new InMemoryRoomRepository();
        var reservations = new InMemoryReservationRepository();
        new SampleReservationSeeder(rooms, reservations).run(null);
        hotelService = new HotelService(hotels, rooms, reservations);
    }

    private static DateRange dec(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    /** HashMap order is not defined, so compare ids as a set. */
    private Set<UUID> search(String location, DateRange stay, int numGuests) {
        return hotelService.getAvailableHotels(location, stay, numGuests).stream()
                .map(Hotel::getId)
                .collect(Collectors.toSet());
    }

    @Test
    void hotelWithOneFreeFittingRoom_isIncluded_hotelWithAllRoomsBooked_isExcluded() {
        // Avenida: Double Deluxe booked, but the Family Room (4) is free -> included.
        // Alfama: its only room is booked -> excluded.
        assertEquals(Set.of(LISBON_AVENIDA_HOTEL), search("Lisbon", dec(20, 23), 2));
    }

    @Test
    void backToBackStay_doesNotBlock() {
        // Alfama is booked 20-22; checkOut is exclusive, so 22-24 is free.
        assertEquals(Set.of(LISBON_AVENIDA_HOTEL, LISBON_ALFAMA_HOTEL), search("Lisbon", dec(22, 24), 2));
    }

    @Test
    void onlyHotelsOfTheRequestedLocation_areReturned() {
        assertEquals(Set.of(LONDON_HOTEL, LONDON_SECOND_HOTEL), search("London", dec(1, 3), 1));
    }

    @Test
    void freeRoomThatIsTooSmall_doesNotCount() {
        // Thames: Double booked 24-27, Single too small, Family Suite fits 3 -> included.
        // Camden: only rooms for 2 -> excluded.
        assertEquals(Set.of(LONDON_HOTEL), search("London", dec(24, 27), 3));
    }

    @Test
    void numGuestsAboveEveryCapacity_returnsNothing() {
        assertEquals(Set.of(), search("Lisbon", dec(1, 3), 5));
    }

    @Test
    void unknownLocation_returnsEmptyNotError() {
        assertEquals(Set.of(), search("Atlantis", dec(20, 23), 2));
    }

    @Test
    void location_isMatchedCaseInsensitively() {
        assertEquals(search("Lisbon", dec(22, 24), 2), search("lisbon", dec(22, 24), 2));
    }
}
