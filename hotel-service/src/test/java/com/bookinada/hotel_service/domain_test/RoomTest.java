package com.bookinada.hotel_service.domain_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Room;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    private static final BigDecimal PRICE = new BigDecimal("120.00");

    // ---- helpers ----------------------------------------------------------

    private static Room room() {
        return new Room("R234", "HO789", "Double Deluxe", 2, PRICE);
    }

    private static DateRange range(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    // ---- construction -----------------------------------------------------

    @Test
    void validRoom_isCreatedWithGivenValues() {
        Room room = room();

        assertEquals("R234", room.getId());
        assertEquals("HO789", room.getHotelId());
        assertEquals("Double Deluxe", room.getType());
        assertEquals(2, room.getCapacity());
        assertEquals(0, PRICE.compareTo(room.getPricePerNight()));
    }

    @Test
    void capacityOfOne_isValid() {
        assertDoesNotThrow(() -> new Room("R1", "HO789", "Single", 1, PRICE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankId_throws(String id) {
        assertThrows(IllegalArgumentException.class,
                () -> new Room(id, "HO789", "Double", 2, PRICE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankHotelId_throws(String hotelId) {
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R234", hotelId, "Double", 2, PRICE));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankType_throws(String type) {
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R234", "HO789", type, 2, PRICE));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void capacityBelowOne_throws(int capacity) {
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R234", "HO789", "Double", capacity, PRICE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1", "-0.01"})
    void nonPositivePrice_throws(String price) {
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R234", "HO789", "Double", 2, new BigDecimal(price)));
    }

    @Test
    void nullPrice_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> new Room("R234", "HO789", "Double", 2, null));
    }

    // ---- canAccommodate ---------------------------------------------------

    @Test
    void canAccommodate_belowCapacity_isTrue() {
        assertTrue(room().canAccommodate(1));
    }

    @Test
    void canAccommodate_exactlyAtCapacity_isTrue() {
        assertTrue(room().canAccommodate(2));
    }

    @Test
    void canAccommodate_aboveCapacity_isFalse() {
        assertFalse(room().canAccommodate(3));
    }

    // ---- priceFor ---------------------------------------------------------

    @Test
    void priceFor_threeNights_isPriceTimesThree() {
        BigDecimal total = room().priceFor(range(20, 23));

        assertEquals(0, new BigDecimal("360.00").compareTo(total));
    }

    @Test
    void priceFor_oneNight_isNightlyPrice() {
        BigDecimal total = room().priceFor(range(20, 21));

        assertEquals(0, PRICE.compareTo(total));
    }

    @Test
    void priceFor_nullStay_throws() {
        assertThrows(NullPointerException.class, () -> room().priceFor(null));
    }

    // ---- equality (entity: identity = id) ---------------------------------

    @Test
    void equals_sameIdAndHotel_isTrueEvenIfOtherFieldsDiffer() {
        Room a = new Room("R234", "HO789", "Double", 2, PRICE);
        Room b = new Room("R234", "HO789", "Suite", 4, new BigDecimal("300.00"));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_sameIdInDifferentHotel_isFalse() {
        Room a = new Room("R234", "HO789", "Double", 2, PRICE);
        Room b = new Room("R234", "HO111", "Double", 2, PRICE);

        assertNotEquals(a, b);
    }

    @Test
    void equals_differentId_isFalseEvenIfOtherFieldsMatch() {
        Room a = new Room("R234", "HO789", "Double", 2, PRICE);
        Room b = new Room("R235", "HO789", "Double", 2, PRICE);

        assertNotEquals(a, b);
    }

    @Test
    void equals_nullAndOtherTypes_isFalse() {
        Room room = room();

        assertNotEquals(null, room);
        assertNotEquals("R234", room);
    }
}
