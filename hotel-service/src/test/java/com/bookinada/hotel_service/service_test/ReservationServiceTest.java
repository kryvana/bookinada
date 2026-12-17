package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.ReservationNotFoundException;
import com.bookinada.hotel_service.repository.ReservationRepository;
import com.bookinada.hotel_service.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final UUID RESERVATION_ID = UUID.fromString("c7d9e1f3-5a2b-4c6d-9e8f-0a1b2c3d4e5f");

    @Mock
    private ReservationRepository reservationRepository;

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
}
