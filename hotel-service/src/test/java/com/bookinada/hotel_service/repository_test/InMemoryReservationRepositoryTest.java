package com.bookinada.hotel_service.repository_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.repository.InMemoryReservationRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryReservationRepositoryTest {

    private final InMemoryReservationRepository reservations = new InMemoryReservationRepository();

    private final UUID hotelId = UUID.randomUUID();
    private final UUID otherHotelId = UUID.randomUUID();
    private final Room room = new Room(UUID.randomUUID(), hotelId, "Double", 2, new BigDecimal("100.00"));
    private final Room otherHotelsRoom = new Room(UUID.randomUUID(), otherHotelId, "Single", 1, new BigDecimal("50.00"));

    private static Reservation booking(Room room) {
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        return Reservation.create(UUID.randomUUID(), UUID.randomUUID(), room, stay, 1, new GuestDetails("Jane", "Doe"));
    }

    @Test
    void findByHotelId_returnsSavedReservationsOfThatHotelOnly() {
        Reservation first = booking(room);
        Reservation second = booking(room);
        reservations.save(first);
        reservations.save(second);
        reservations.save(booking(otherHotelsRoom));

        List<Reservation> result = reservations.findByHotelId(hotelId);

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(first, second)));
    }

    @Test
    void findByHotelId_hotelWithoutReservations_isEmpty() {
        assertTrue(reservations.findByHotelId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findByRoomId_returnsOnlyThatRoomsReservations() {
        Room sameHotelOtherRoom = new Room(UUID.randomUUID(), hotelId, "Single", 1, new BigDecimal("60.00"));
        Reservation forRoom = booking(room);
        reservations.save(forRoom);
        reservations.save(booking(sameHotelOtherRoom));

        assertEquals(List.of(forRoom), reservations.findByRoomId(room.getId()));
    }

    @Test
    void findByRoomId_roomWithoutReservations_isEmpty() {
        assertTrue(reservations.findByRoomId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findById_savedReservation_isFound() {
        Reservation reservation = booking(room);
        reservations.save(reservation);

        assertEquals(java.util.Optional.of(reservation), reservations.findById(reservation.getId()));
    }

    @Test
    void findById_unknownId_isEmpty() {
        assertTrue(reservations.findById(UUID.randomUUID()).isEmpty());
    }
}
