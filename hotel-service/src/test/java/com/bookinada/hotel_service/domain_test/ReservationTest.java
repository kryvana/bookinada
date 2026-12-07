package com.bookinada.hotel_service.domain_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {

    private Room room;
    private DateRange stay;
    private GuestDetails guest;

    @BeforeEach
    void setUp() {
        room = new Room("R234", "HO789", "Double Deluxe", 2, new BigDecimal("120.00"));
        stay = range(20, 23); // 3 nights
        guest = new GuestDetails("Jane", "Doe");
    }

    private static DateRange range(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    private Reservation reservation(String id) {
        return Reservation.create(id, room, stay, 2, guest);
    }

    // ---------- create: success ----------

    @Test
    void create_validInput_copiesHotelAndRoomIdsFromRoom() {
        Reservation reservation = reservation("RE457");

        assertEquals("RE457", reservation.getId());
        assertEquals("HO789", reservation.getHotelId());
        assertEquals("R234", reservation.getRoomId());
    }

    @Test
    void create_validInput_storesStayGuestAndNumberOfGuests() {
        Reservation reservation = reservation("RE457");

        assertEquals(stay, reservation.getStay());
        assertEquals(guest, reservation.getGuestDetails());
        assertEquals(2, reservation.getNumberOfGuests());
    }

    @Test
    void create_threeNights_totalPriceIsPricePerNightTimesNights() {
        Reservation reservation = reservation("RE457");

        // compareTo ignores scale (360 vs 360.00)
        assertEquals(0, new BigDecimal("360.00").compareTo(reservation.getTotalPrice()));
    }

    @Test
    void create_guestsEqualToCapacity_succeeds() {
        assertDoesNotThrow(() -> Reservation.create("RE1", room, stay, 2, guest));
    }

    // ---------- create: failure ----------

    @Test
    void create_guestsExceedCapacity_throwsCapacityExceeded() {
        assertThrows(CapacityExceededException.class,
                () -> Reservation.create("RE1", room, stay, 3, guest));
    }

    @Test
    void create_zeroGuests_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create("RE1", room, stay, 0, guest));
    }

    @Test
    void create_negativeGuests_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create("RE1", room, stay, -1, guest));
    }

    @Test
    void create_nullRoom_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create("RE1", null, stay, 2, guest));
    }

    @Test
    void create_nullStay_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create("RE1", room, null, 2, guest));
    }

    @Test
    void create_nullGuest_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class,
                () -> Reservation.create("RE1", room, stay, 2, null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void create_nullOrBlankId_throwsIllegalArgument(String badId) {
        assertThrows(IllegalArgumentException.class,
                () -> Reservation.create(badId, room, stay, 2, guest));
    }

    // ---------- overlaps ----------

    @Test
    void overlaps_overlappingRange_isTrue() {
        assertTrue(reservation("RE1").overlaps(range(22, 25)));
    }

    @Test
    void overlaps_rangeInsideStay_isTrue() {
        assertTrue(reservation("RE1").overlaps(range(21, 22)));
    }

    @Test
    void overlaps_identicalRange_isTrue() {
        assertTrue(reservation("RE1").overlaps(range(20, 23)));
    }

    @Test
    void overlaps_backToBackAfterStay_isFalse() {
        assertFalse(reservation("RE1").overlaps(range(23, 25)));
    }

    @Test
    void overlaps_backToBackBeforeStay_isFalse() {
        assertFalse(reservation("RE1").overlaps(range(18, 20)));
    }

    @Test
    void overlaps_completelySeparateRange_isFalse() {
        assertFalse(reservation("RE1").overlaps(range(26, 28)));
    }

    // ---------- isForRoom ----------

    @Test
    void isForRoom_sameRoom_isTrue() {
        assertTrue(reservation("RE1").isForRoom(room));
    }

    @Test
    void isForRoom_otherRoom_isFalse() {
        Room other = new Room("R999", "HO789", "Single", 1, new BigDecimal("80.00"));

        assertFalse(reservation("RE1").isForRoom(other));
    }

    @Test
    void isForRoom_sameRoomIdInOtherHotel_isFalse() {
        Room sameIdOtherHotel = new Room("R234", "HO111", "Double Deluxe", 2, new BigDecimal("120.00"));

        assertFalse(reservation("RE1").isForRoom(sameIdOtherHotel));
    }

    // ---------- equals / hashCode ----------

    @Test
    void equals_sameId_isEqualEvenIfOtherFieldsDiffer() {
        Reservation first = Reservation.create("RE1", room, range(20, 23), 2, guest);
        Reservation second = Reservation.create("RE1", room, range(25, 27), 1, new GuestDetails("John", "Smith"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void equals_differentId_isNotEqual() {
        assertNotEquals(reservation("RE1"), reservation("RE2"));
    }

    @Test
    void equals_nullAndOtherType_isFalse() {
        Reservation reservation = reservation("RE1");

        assertNotEquals(null, reservation);
        assertNotEquals("RE1", reservation);
    }
}
