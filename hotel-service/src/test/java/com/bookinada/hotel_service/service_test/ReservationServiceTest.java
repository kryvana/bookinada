package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomUnavailableException;
import com.bookinada.hotel_service.repository.ReservationRepository;
import com.bookinada.hotel_service.service.HotelService;
import com.bookinada.hotel_service.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final UUID RESERVATION_ID = UUID.fromString("c7d9e1f3-5a2b-4c6d-9e8f-0a1b2c3d4e5f");

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private HotelService hotelService;

    @InjectMocks
    private ReservationService reservationService;

    private static Reservation sampleReservation() {
        Room room = new Room(UUID.randomUUID(), UUID.randomUUID(), "Double Deluxe", 2, new BigDecimal("120.00"));
        DateRange stay = new DateRange(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));
        return Reservation.create(RESERVATION_ID, UUID.randomUUID(), room, stay, 2, new GuestDetails("Jane", "Doe"));
    }

    @Test
    void getReservation_existingId_returnsIt() {
        // Arrange
        Reservation reservation = sampleReservation();
        when(reservationRepository.findById(RESERVATION_ID)).thenReturn(Optional.of(reservation));

        // Act
        Reservation result = reservationService.getReservation(RESERVATION_ID);

        // Assert
        assertSame(reservation, result);
    }

    @Test
    void getReservation_unknownId_throwsReservationNotFoundWithIdInMessage() {
        // Arrange
        when(reservationRepository.findById(RESERVATION_ID)).thenReturn(Optional.empty());

        // Act
        ReservationNotFoundException ex = assertThrows(ReservationNotFoundException.class,
                () -> reservationService.getReservation(RESERVATION_ID));

        // Assert
        assertEquals("RESERVATION_NOT_FOUND", ex.getCode());
        assertTrue(ex.getMessage().contains(RESERVATION_ID.toString()));
    }

    // ---------- createReservation ----------

    private static final UUID USER_ID = UUID.fromString("9d8c7b6a-0000-4000-8000-000000000099");
    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");
    private static final UUID ROOM_ID = UUID.fromString("8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b");
    private static final Room DOUBLE = new Room(ROOM_ID, HOTEL_ID, "Double Deluxe", 2, new BigDecimal("120.00"));
    private static final GuestDetails JANE = new GuestDetails("Jane", "Doe");

    private static DateRange dec(int from, int to) {
        return new DateRange(LocalDate.of(2026, 12, from), LocalDate.of(2026, 12, to));
    }

    private static Reservation existingBooking(DateRange stay) {
        return Reservation.create(UUID.randomUUID(), UUID.randomUUID(), DOUBLE, stay, 1, new GuestDetails("Other", "Guest"));
    }

    @Test
    void createReservation_freeRoom_savesAndReturnsReservationWithAllData() {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(DOUBLE);
        when(reservationRepository.findByRoomId(ROOM_ID)).thenReturn(List.of());

        Reservation result = reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(20, 23), JANE, 2);

        assertNotNull(result.getId());
        assertEquals(USER_ID, result.getUserId());
        assertEquals(HOTEL_ID, result.getHotelId());
        assertEquals(ROOM_ID, result.getRoomId());
        assertEquals(dec(20, 23), result.getStay());
        assertEquals(2, result.getNumberOfGuests());
        assertEquals(JANE, result.getGuestDetails());
        assertEquals(0, new BigDecimal("360.00").compareTo(result.getTotalPrice())); // 3 nights x 120
        verify(reservationRepository).save(result);
    }

    @Test
    void createReservation_generatesANewIdEachTime() {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(DOUBLE);
        when(reservationRepository.findByRoomId(ROOM_ID)).thenReturn(List.of());

        Reservation first = reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(1, 3), JANE, 1);
        Reservation second = reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(5, 7), JANE, 1);

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void createReservation_overlappingBooking_throwsRoomUnavailable_andSavesNothing() {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(DOUBLE);
        when(reservationRepository.findByRoomId(ROOM_ID)).thenReturn(List.of(existingBooking(dec(20, 23))));

        RoomUnavailableException ex = assertThrows(RoomUnavailableException.class,
                () -> reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(22, 25), JANE, 2));

        assertEquals("ROOM_UNAVAILABLE", ex.getCode());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void createReservation_backToBackStay_isAllowed() {
        // Existing booking ends on the 23rd; checkOut is exclusive, so a stay starting on the 23rd is free.
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(DOUBLE);
        when(reservationRepository.findByRoomId(ROOM_ID)).thenReturn(List.of(existingBooking(dec(20, 23))));

        assertDoesNotThrow(() -> reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(23, 25), JANE, 2));
    }

    @Test
    void createReservation_roomNotFoundOrInOtherHotel_propagates404_andSavesNothing() {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenThrow(new RoomNotFoundException("Room " + ROOM_ID + " was not found"));

        assertThrows(RoomNotFoundException.class,
                () -> reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(20, 23), JANE, 2));

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void createReservation_tooManyGuests_throwsCapacityExceeded_andSavesNothing() {
        when(hotelService.getRoom(HOTEL_ID, ROOM_ID)).thenReturn(DOUBLE);
        when(reservationRepository.findByRoomId(ROOM_ID)).thenReturn(List.of());

        assertThrows(CapacityExceededException.class,
                () -> reservationService.createReservation(USER_ID, HOTEL_ID, ROOM_ID, dec(20, 23), JANE, 3));

        verify(reservationRepository, never()).save(any());
    }
}
