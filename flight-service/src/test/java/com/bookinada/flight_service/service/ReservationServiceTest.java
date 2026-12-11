package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.domain.FlightReservation;
import com.bookinada.flight_service.domain.Passenger;
import com.bookinada.flight_service.domain.ReservedPassenger;

import com.bookinada.flight_service.dto.FlightReservationRequest;

import com.bookinada.flight_service.exception.BadRequestException;
import com.bookinada.flight_service.exception.FlightNotFoundException;
import com.bookinada.flight_service.exception.InsufficientSeatsException;
import com.bookinada.flight_service.exception.InvalidRequestException;

import com.bookinada.flight_service.repository.FlightRepository;
import com.bookinada.flight_service.repository.ReservationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)

class ReservationServiceTest {
@Mock
private FlightService flightService;

    @Mock
    private ReservationRepository reservationRepository;
    @InjectMocks
    private ReservationService reservationService;

    private static Flight flightWithSeats(String... seats) {   // a real domain object: its logic is part of the test
        return new Flight("FL1", "XX100", "MUC", "LIS",
                OffsetDateTime.parse("2026-12-20T10:00:00+01:00"),
                OffsetDateTime.parse("2026-12-20T12:15:00+00:00"),
                new BigDecimal("100.00"),
                List.of(seats));
    }
    private static FlightReservationRequest requestFor(String... firstNames) {
        return new FlightReservationRequest(
                Arrays.stream(firstNames).map(name -> new Passenger(name, "Doe")).toList());
    }

    @Test
    void createReservation_assignsSeatsCalculatesPriceAndSaves() {
        Flight flight = flightWithSeats("1A", "1B", "1C");
        when(flightService.getFlightById("FL1")).thenReturn(flight);
        when(reservationRepository.save(any(FlightReservation.class)))
                .thenAnswer(call -> call.getArgument(0));         // "save" returns what it was given

        FlightReservation reservation =
                reservationService.createReservation("FL1", requestFor("Jane", "Jon"));

        assertEquals("FL1", reservation.flightId());
        assertEquals(List.of("Jane", "Jon"),
                reservation.passengers().stream().map(ReservedPassenger::firstName).toList());
        assertEquals(List.of("1A", "1B"),
                reservation.passengers().stream().map(ReservedPassenger::seat).toList());
        assertEquals(0, new BigDecimal("200.00").compareTo(reservation.totalPrice()));
        assertEquals(1, flight.getAvailableSeats());
        verify(reservationRepository).save(reservation);          // it was really stored
    }

    @Test
    void createReservation_notEnoughSeats_savesNothing() {
        Flight flight = flightWithSeats("1A");
        when(flightService.getFlightById("FL1")).thenReturn(flight);

        assertThrows(InsufficientSeatsException.class,
                () -> reservationService.createReservation("FL1", requestFor("Jane", "Jon")));

        assertEquals(1, flight.getAvailableSeats());              // no seat was taken
        verifyNoInteractions(reservationRepository);              // nothing was stored
    }

    @Test
    void createReservation_unknownFlight_savesNothing() {
        when(flightService.getFlightById("FL999"))
                .thenThrow(new FlightNotFoundException("Flight not found: FL999"));

        assertThrows(FlightNotFoundException.class,
                () -> reservationService.createReservation("FL999", requestFor("Jane")));

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void createReservation_twoBookings_getDifferentIdsAndSeats() {
        Flight flight = flightWithSeats("1A", "1B");
        when(flightService.getFlightById("FL1")).thenReturn(flight);
        when(reservationRepository.save(any(FlightReservation.class)))
                .thenAnswer(call -> call.getArgument(0));

        FlightReservation first = reservationService.createReservation("FL1", requestFor("Jane"));
        FlightReservation second = reservationService.createReservation("FL1", requestFor("Jon"));

        assertNotEquals(first.reservationId(), second.reservationId());
        assertNotEquals(first.passengers().get(0).seat(), second.passengers().get(0).seat());
    }
//    @Test -> covered by first
//    void createReservation_returnsSuccessfulReservation() {
//        FlightReservation reservation =
//                reservationService.createReservation(
//                        "FL123", createRequest(2)
//                );
//
//        assertNotNull(reservation.reservationId());
//        assertFalse(reservation.reservationId().isBlank());
//        assertEquals("FL123", reservation.flightId());
//        assertEquals(2, reservation.passengers().size());
//
//        assertEquals(
//                0,
//                new BigDecimal("800.00")
//                        .compareTo(reservation.totalPrice())
//        );
//    }

//    @Test -> covered by first
//    void createReservation_assignsCorrectPassengerDetails() {
//        FlightReservationRequest request =
//                new FlightReservationRequest(
//                        List.of(
//                                new Passenger("Jane", "Doe"),
//                                new Passenger("Jon", "Smith")
//                        )
//                );
//
//        FlightReservation reservation =
//                reservationService.createReservation(
//                        "FL123", request
//                );
//
//        ReservedPassenger first =
//                reservation.passengers().get(0);
//
//        ReservedPassenger second =
//                reservation.passengers().get(1);
//
//        assertEquals("Jane", first.firstName());
//        assertEquals("Doe", first.lastName());
//        assertEquals("Jon", second.firstName());
//        assertEquals("Smith", second.lastName());
//
//        assertNotEquals(
//                first.passengerId(), second.passengerId()
//        );
//
//        assertNotEquals(first.seat(), second.seat());
//    }

//    @Test -> covered by first
//    void createReservation_reducesAvailableSeats() {
//        Flight flight = flightService.getFlightById("FL123");
//
//        assertEquals(5, flight.getAvailableSeats());
//
//        reservationService.createReservation(
//                "FL123", createRequest(2)
//        );
//
//        assertEquals(3, flight.getAvailableSeats());
//    }
//
//    @Test -> covered by first
//    void createReservation_storesReservation() {
//        FlightReservation reservation =
//                reservationService.createReservation(
//                        "FL123", createRequest(2)
//                );
//
//        FlightReservation storedReservation =
//                reservationRepository
//                        .findById(reservation.reservationId())
//                        .orElseThrow();
//
//        assertEquals(reservation, storedReservation);
//        assertEquals(1, reservationRepository.findAll().size());
//    }



//    @Test  -> covered by second
//    void createReservation_rejectsInsufficientSeats() {
//        assertThrows(
//                InsufficientSeatsException.class,
//                () -> reservationService.createReservation(
//                        "FL123", createRequest(6)
//                )
//        );
//
//        assertEquals(
//                5,
//                flightService.getFlightById("FL123")
//                        .getAvailableSeats()
//        );
//
//        assertTrue(reservationRepository.findAll().isEmpty());
//    }

//    @Test -> covered by second
//    void createReservation_rejectsSoldOutFlight() {
//        assertThrows(
//                InsufficientSeatsException.class,
//                () -> reservationService.createReservation(
//                        "FL567", createRequest(1)
//                )
//        );
//
//        assertTrue(reservationRepository.findAll().isEmpty());
//    }


//    @Test
//    void createReservation_rejectsEmptyPassengerList() {
//        assertThrows(
//                InvalidRequestException.class,
//                () -> reservationService.createReservation(
//                        "FL123", createRequest(0)
//                )
//        );
//    }

//    @Test
//    void createReservation_rejectsMissingPassengerList() {
//        FlightReservationRequest request =
//                new FlightReservationRequest(null);
//
//        assertThrows(
//                BadRequestException.class,
//                () -> reservationService.createReservation(
//                        "FL123", request
//                )
//        );
//    }

//    @Test
//    void createReservation_rejectsMissingPassengerName() {
//        FlightReservationRequest request =
//                new FlightReservationRequest(
//                        List.of(new Passenger("Jane", null))
//                );
//
//        assertThrows(
//                BadRequestException.class,
//                () -> reservationService.createReservation(
//                        "FL123", request
//                )
//        );
//    }
//
//    @Test
//    void createReservation_rejectsBlankPassengerName() {
//        FlightReservationRequest request =
//                new FlightReservationRequest(
//                        List.of(new Passenger("", "Doe"))
//                );
//
//        assertThrows(
//                InvalidRequestException.class,
//                () -> reservationService.createReservation(
//                        "FL123", request
//                )
//        );
//    }
//
//    @Test
//    void createReservation_invalidRequestDoesNotModifyFlight() {
//        FlightReservationRequest request =
//                new FlightReservationRequest(
//                        List.of(
//                                new Passenger("Jane", "Doe"),
//                                new Passenger("", "Smith")
//                        )
//                );
//
//        assertThrows(
//                InvalidRequestException.class,
//                () -> reservationService.createReservation(
//                        "FL123", request
//                )
//        );
//
//        assertEquals(
//                5,
//                flightService.getFlightById("FL123")
//                        .getAvailableSeats()
//        );
//
//        assertTrue(reservationRepository.findAll().isEmpty());
//    }



}