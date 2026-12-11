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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private FlightService flightService;
    private ReservationService reservationService;
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        FlightRepository flightRepository =
                new FlightRepository();

        reservationRepository = new ReservationRepository();

        flightService = new FlightService(flightRepository);

        reservationService = new ReservationService(
                flightService,
                reservationRepository
        );
    }

    private FlightReservationRequest createRequest(
            int numberOfPassengers
    ) {
        List<Passenger> passengers =
                java.util.stream.IntStream
                        .range(0, numberOfPassengers)
                        .mapToObj(i -> new Passenger(
                                "Passenger" + i,
                                "Doe"
                        ))
                        .toList();

        return new FlightReservationRequest(passengers);
    }

    @Test
    void createReservation_returnsSuccessfulReservation() {
        FlightReservation reservation =
                reservationService.createReservation(
                        "FL123", createRequest(2)
                );

        assertNotNull(reservation.reservationId());
        assertFalse(reservation.reservationId().isBlank());
        assertEquals("FL123", reservation.flightId());
        assertEquals(2, reservation.passengers().size());

        assertEquals(
                0,
                new BigDecimal("800.00")
                        .compareTo(reservation.totalPrice())
        );
    }

    @Test
    void createReservation_assignsCorrectPassengerDetails() {
        FlightReservationRequest request =
                new FlightReservationRequest(
                        List.of(
                                new Passenger("Jane", "Doe"),
                                new Passenger("Jon", "Smith")
                        )
                );

        FlightReservation reservation =
                reservationService.createReservation(
                        "FL123", request
                );

        ReservedPassenger first =
                reservation.passengers().get(0);

        ReservedPassenger second =
                reservation.passengers().get(1);

        assertEquals("Jane", first.firstName());
        assertEquals("Doe", first.lastName());
        assertEquals("Jon", second.firstName());
        assertEquals("Smith", second.lastName());

        assertNotEquals(
                first.passengerId(), second.passengerId()
        );

        assertNotEquals(first.seat(), second.seat());
    }

    @Test
    void createReservation_reducesAvailableSeats() {
        Flight flight = flightService.getFlightById("FL123");

        assertEquals(5, flight.getAvailableSeats());

        reservationService.createReservation(
                "FL123", createRequest(2)
        );

        assertEquals(3, flight.getAvailableSeats());
    }

    @Test
    void createReservation_storesReservation() {
        FlightReservation reservation =
                reservationService.createReservation(
                        "FL123", createRequest(2)
                );

        FlightReservation storedReservation =
                reservationRepository
                        .findById(reservation.reservationId())
                        .orElseThrow();

        assertEquals(reservation, storedReservation);
        assertEquals(1, reservationRepository.findAll().size());
    }

    @Test
    void createReservation_assignsUniqueReservationIds() {
        FlightReservation first =
                reservationService.createReservation(
                        "FL123", createRequest(1)
                );

        FlightReservation second =
                reservationService.createReservation(
                        "FL123", createRequest(1)
                );

        assertNotEquals(
                first.reservationId(),
                second.reservationId()
        );
    }

    @Test
    void createReservation_doesNotAssignSameSeatTwice() {
        FlightReservation first =
                reservationService.createReservation(
                        "FL123", createRequest(1)
                );

        FlightReservation second =
                reservationService.createReservation(
                        "FL123", createRequest(1)
                );

        assertNotEquals(
                first.passengers().get(0).seat(),
                second.passengers().get(0).seat()
        );
    }

    @Test
    void createReservation_allowsBookingAllRemainingSeats() {
        FlightReservation reservation =
                reservationService.createReservation(
                        "FL123", createRequest(5)
                );

        assertEquals(5, reservation.passengers().size());

        assertEquals(
                0,
                flightService.getFlightById("FL123")
                        .getAvailableSeats()
        );
    }

    @Test
    void createReservation_rejectsInsufficientSeats() {
        assertThrows(
                InsufficientSeatsException.class,
                () -> reservationService.createReservation(
                        "FL123", createRequest(6)
                )
        );

        assertEquals(
                5,
                flightService.getFlightById("FL123")
                        .getAvailableSeats()
        );

        assertTrue(reservationRepository.findAll().isEmpty());
    }

    @Test
    void createReservation_rejectsSoldOutFlight() {
        assertThrows(
                InsufficientSeatsException.class,
                () -> reservationService.createReservation(
                        "FL567", createRequest(1)
                )
        );

        assertTrue(reservationRepository.findAll().isEmpty());
    }

    @Test
    void createReservation_rejectsNonexistentFlight() {
        assertThrows(
                FlightNotFoundException.class,
                () -> reservationService.createReservation(
                        "FL999", createRequest(1)
                )
        );

        assertTrue(reservationRepository.findAll().isEmpty());
    }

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

    @Test
    void createReservation_updatesFlightSearchResults() {
        reservationService.createReservation(
                "FL123", createRequest(2)
        );

        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS",
                LocalDate.of(2026, 12, 20), 4
        );

        assertEquals(1, flights.size());
        assertEquals("FL234", flights.get(0).getId());
    }

    @Test
    void createReservation_preventsConcurrentOverbooking()
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        Callable<Boolean> bookingTask = () -> {
            readyLatch.countDown();
            startLatch.await();

            try {
                reservationService.createReservation(
                        "FL456", createRequest(2)
                );

                return true;

            } catch (InsufficientSeatsException ex) {
                return false;
            }
        };

        try {
            Future<Boolean> firstBooking =
                    executor.submit(bookingTask);

            Future<Boolean> secondBooking =
                    executor.submit(bookingTask);

            // Wait until both threads are ready
            assertTrue(
                    readyLatch.await(5, TimeUnit.SECONDS)
            );

            // Release both threads at approximately the same time
            startLatch.countDown();

            boolean firstSucceeded =
                    firstBooking.get(5, TimeUnit.SECONDS);

            boolean secondSucceeded =
                    secondBooking.get(5, TimeUnit.SECONDS);

            int successfulBookings =
                    (firstSucceeded ? 1 : 0)
                    + (secondSucceeded ? 1 : 0);

            assertEquals(1, successfulBookings);

            assertEquals(
                    0,
                    flightService.getFlightById("FL456")
                            .getAvailableSeats()
            );

            assertEquals(
                    1,
                    reservationRepository.findAll().size()
            );

        } finally {
            executor.shutdownNow();
        }
    }

}