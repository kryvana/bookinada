package com.bookinada.hotel_service.domain_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static com.bookinada.hotel_service.domain_test.TestIds.id;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    private static final UUID USER = id("USER1");

    private Room room;
    private DateRange stay;
    private GuestDetails guest;

    @BeforeEach
    void setUp() {
        room = new Room(id("R234"), id("HO789"), "Double Deluxe", 2, new BigDecimal("120.00"));
        stay = range(20, 23); // 3 nights
        guest = new GuestDetails("Jane", "Doe");
    }

    private static DateRange range(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    private Reservation reservation(UUID id) {
        return Reservation.create(id, USER, room, stay, 2, guest);
    }

    // ---------- create: success ----------

    @Test
    void create_validInput_copiesHotelAndRoomIdsFromRoom() {
        Reservation reservation = reservation(id("RE457"));

        assertEquals(id("RE457"), reservation.getId());
        assertEquals(id("HO789"), reservation.getHotelId());
        assertEquals(id("R234"), reservation.getRoomId());
    }

    @Test
    void create_validInput_storesStayGuestAndNumberOfGuests() {
        Reservation reservation = reservation(id("RE457"));

        assertEquals(stay, reservation.getStay());
        assertEquals(guest, reservation.getGuestDetails());
        assertEquals(2, reservation.getNumberOfGuests());
    }

    @Test
    void create_threeNights_totalPriceIsPricePerNightTimesNights() {
        Reservation reservation = reservation(id("RE457"));

        // compareTo ignores scale (360 vs 360.00)
        assertEquals(0, new BigDecimal("360.00").compareTo(reservation.getTotalPrice()));
    }

    @Test
    void create_guestsEqualToCapacity_succeeds() {
        assertDoesNotThrow(() -> Reservation.create(id("RE1"), USER, room, stay, 2, guest));
    }

    // ---------- create: failure ----------

    @Test
    void create_guestsExceedCapacity_throwsCapacityExceeded() {
        assertThrows(CapacityExceededException.class,
                () -> Reservation.create(id("RE1"), USER, room, stay, 3, guest));
    }

    @Test
    void create_zeroGuests_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create(id("RE1"), USER, room, stay, 0, guest));
    }

    @Test
    void create_negativeGuests_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create(id("RE1"), USER, room, stay, -1, guest));
    }

    @Test
    void create_nullRoom_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create(id("RE1"), USER, null, stay, 2, guest));
    }

    @Test
    void create_nullStay_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create(id("RE1"), USER, room, null, 2, guest));
    }

    @Test
    void create_nullGuest_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create(id("RE1"), USER, room, stay, 2, null));
    }

    @Test
    void create_validInput_storesUserId() {
        assertEquals(USER, reservation(id("RE457")).getUserId());
    }

    @Test
    void create_nullUserId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create(id("RE1"), null, room, stay, 2, guest));
    }

    @Test
    void create_nullId_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create(null, USER, room, stay, 2, guest));
    }

    // ---------- overlaps ----------

    @Test
    void overlaps_overlappingRange_isTrue() {
        assertTrue(reservation(id("RE1")).overlaps(range(22, 25)));
    }

    @Test
    void overlaps_rangeInsideStay_isTrue() {
        assertTrue(reservation(id("RE1")).overlaps(range(21, 22)));
    }

    @Test
    void overlaps_identicalRange_isTrue() {
        assertTrue(reservation(id("RE1")).overlaps(range(20, 23)));
    }

    @Test
    void overlaps_backToBackAfterStay_isFalse() {
        assertFalse(reservation(id("RE1")).overlaps(range(23, 25)));
    }

    @Test
    void overlaps_backToBackBeforeStay_isFalse() {
        assertFalse(reservation(id("RE1")).overlaps(range(18, 20)));
    }

    @Test
    void overlaps_completelySeparateRange_isFalse() {
        assertFalse(reservation(id("RE1")).overlaps(range(26, 28)));
    }

    // ---------- isForRoom ----------

    @Test
    void isForRoom_sameRoom_isTrue() {
        assertTrue(reservation(id("RE1")).isForRoom(room));
    }

    @Test
    void isForRoom_otherRoom_isFalse() {
        Room other = new Room(id("R999"), id("HO789"), "Single", 1, new BigDecimal("80.00"));

        assertFalse(reservation(id("RE1")).isForRoom(other));
    }

    // ---------- equals / hashCode ----------

    @Test
    void equals_sameId_isEqualEvenIfOtherFieldsDiffer() {
        Reservation first = Reservation.create(id("RE1"), USER, room, range(20, 23), 2, guest);
        Reservation second = Reservation.create(id("RE1"), USER, room, range(25, 27), 1, new GuestDetails("John", "Smith"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equals_differentId_isNotEqual() {
        assertNotEquals(reservation(id("RE1")), reservation(id("RE2")));
    }

    @Test
    void equals_nullAndOtherType_isFalse() {
        Reservation reservation = reservation(id("RE1"));

        assertNotEquals(null, reservation);
        assertNotEquals(id("RE1"), reservation);
    }
}
