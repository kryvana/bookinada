package com.bookinada.hotel_service.domain_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.exceptions.InvalidDateRangeException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class DateRangeTest {
    @Test
    void validRange_isCreated() {
        var range = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        assertEquals(3, range.nights());
    }

    @Test
    void checkOutBeforeCheckIn_throws() { /* 23 -> 20 */
        assertThrows(InvalidDateRangeException.class, () -> new DateRange(LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 20)));
    }

    @Test
    void sameDay_throws() { /* 20 -> 20 */
        assertThrows(InvalidDateRangeException.class, () -> new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)));
    }

    @Test
    void nullDates_throw() {
        assertThrows(InvalidRequestException.class, () -> new DateRange(null, null));
    }

    @Test
    void overlaps_backToBack_isFalse() { /* 20-23 vs 23-25 */
        var range1 = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        var range2 = new DateRange(LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 25));
        assertFalse(range1.overlaps(range2));
    }

    @Test
    void overlaps_partialAndContained_isTrue() { /* 20-23 vs 22-25, and 20-30 vs 22-25 */
        var range1 = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        var range2 = new DateRange(LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 25));
        assertTrue(range1.overlaps(range2));
        var range3 = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 30));
        var range4 = new DateRange(LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 25));
        assertTrue(range3.overlaps(range4));
    }

    // ---------- toStay: optional checkIn/checkOut query parameters ----------

    @Test
    void toStay_bothNull_isNullMeaningNoFilter() {
        assertNull(DateRange.toStay(null, null));
    }

    @Test
    void toStay_bothSet_isTheRange() {
        assertEquals(new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23)),
                DateRange.toStay(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23)));
    }

    @Test
    void toStay_onlyOneSet_throwsInvalidRequest() {
        assertThrows(InvalidRequestException.class, () -> DateRange.toStay(LocalDate.of(2026, 12, 20), null));
        assertThrows(InvalidRequestException.class, () -> DateRange.toStay(null, LocalDate.of(2026, 12, 23)));
    }

    @Test
    void toStay_wrongOrder_throwsInvalidDates() {
        assertThrows(InvalidDateRangeException.class,
                () -> DateRange.toStay(LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 20)));
    }
}
