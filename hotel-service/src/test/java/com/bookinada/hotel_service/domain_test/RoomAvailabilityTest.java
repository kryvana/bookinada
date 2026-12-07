package com.bookinada.hotel_service.domain_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.RoomAvailability;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomAvailabilityTest {

    private static final GuestDetails GUEST = new GuestDetails("Jane", "Doe");

    private final Room doubleRoom = new Room("R234", "HO789", "Double Deluxe", 2, new BigDecimal("120.00"));
    private final Room single = new Room("R235", "HO789", "Single", 1, new BigDecimal("80.00"));
    private final DateRange stay = range(20, 23);

    private static DateRange range(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    private static Reservation booking(Room room, DateRange stay) {
        return Reservation.create("RE-" + room.getId() + "-" + stay.checkIn(), room, stay, 1, GUEST);
    }

    // ---------- isFree ----------

    @Test
    void isFree_noReservations_isTrue() {
        assertTrue(RoomAvailability.isFree(doubleRoom, stay, List.of()));
    }

    @Test
    void isFree_overlappingReservation_isFalse() {
        assertFalse(RoomAvailability.isFree(doubleRoom, stay, List.of(booking(doubleRoom, range(22, 25)))));
    }

    @Test
    void isFree_backToBackReservations_isTrue() {
        var existing = List.of(booking(doubleRoom, range(18, 20)), booking(doubleRoom, range(23, 25)));

        assertTrue(RoomAvailability.isFree(doubleRoom, stay, existing));
    }

    @Test
    void isFree_overlappingReservationForOtherRoom_isTrue() {
        assertTrue(RoomAvailability.isFree(doubleRoom, stay, List.of(booking(single, stay))));
    }

    @Test
    void isFree_overlappingReservationForSameRoomIdInOtherHotel_isTrue() {
        Room sameIdOtherHotel = new Room("R234", "HO111", "Double", 2, new BigDecimal("100.00"));

        assertTrue(RoomAvailability.isFree(doubleRoom, stay, List.of(booking(sameIdOtherHotel, stay))));
    }

    // ---------- freeRooms ----------

    @Test
    void freeRooms_noReservations_returnsAllRoomsThatFit() {
        assertEquals(List.of(doubleRoom, single),
                RoomAvailability.freeRooms(List.of(doubleRoom, single), stay, 1, List.of()));
    }

    @Test
    void freeRooms_oneRoomBooked_returnsTheOtherRoom() {
        var existing = List.of(booking(single, stay));

        assertEquals(List.of(doubleRoom),
                RoomAvailability.freeRooms(List.of(doubleRoom, single), stay, 1, existing));
    }

    @Test
    void freeRooms_roomTooSmall_isExcluded() {
        assertEquals(List.of(doubleRoom),
                RoomAvailability.freeRooms(List.of(doubleRoom, single), stay, 2, List.of()));
    }

    @Test
    void freeRooms_allBookedOrTooSmall_isEmpty() {
        var existing = List.of(booking(doubleRoom, range(21, 22)));

        assertTrue(RoomAvailability.freeRooms(List.of(doubleRoom, single), stay, 2, existing).isEmpty());
    }
}
