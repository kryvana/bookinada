package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.domain.FlightReservation;
import com.bookinada.flight_service.domain.Passenger;
import com.bookinada.flight_service.dto.FlightReservationRequest;
import com.bookinada.flight_service.repository.FlightRepository;
import com.bookinada.flight_service.repository.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

//these tests check how real objects work together
public class ReservationServiceIntegrationTest {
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

            } catch (com.bookinada.flight_service.exception.InsufficientSeatsException ex) {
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
    @Test
    void createReservation_rejectsNonexistentFlight() {
        assertThrows(
                com.bookinada.flight_service.exception.FlightNotFoundException.class,
                () -> reservationService.createReservation(
                        "FL999", createRequest(1)
                )
        );

        assertTrue(reservationRepository.findAll().isEmpty());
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
}
