package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.exception.FlightNotFoundException;
import com.bookinada.flight_service.exception.InvalidRequestException;
import com.bookinada.flight_service.repository.FlightRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightServiceTest {

    private FlightService flightService;

    private static final LocalDate DEPARTURE_DATE =
            LocalDate.of(2026, 12, 20);

    @BeforeEach
    void setUp() {
        FlightRepository flightRepository =
                new FlightRepository();

        flightService = new FlightService(flightRepository);
    }

    @Test
    void searchFlights_returnsMatchingFlights() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS", DEPARTURE_DATE, 2
        );

        assertEquals(2, flights.size());

        assertEquals(
                List.of("FL123", "FL234"),
                flights.stream().map(Flight::getId).toList()
        );
    }

    @Test
    void searchFlights_filtersByOrigin() {
        List<Flight> flights = flightService.searchFlights(
                "BER", "LIS", DEPARTURE_DATE, 1
        );

        assertTrue(flights.isEmpty());
    }

    @Test
    void searchFlights_filtersByDestination() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "MAD", DEPARTURE_DATE, 1
        );

        assertEquals(1, flights.size());
        assertEquals("FL345", flights.get(0).getId());
    }

    @Test
    void searchFlights_filtersByDepartureDate() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS",
                LocalDate.of(2026, 12, 21), 1
        );

        assertEquals(1, flights.size());
        assertEquals("FL456", flights.get(0).getId());
    }

    @Test
    void searchFlights_filtersByAvailableSeats() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS", DEPARTURE_DATE, 6
        );

        assertEquals(1, flights.size());
        assertEquals("FL234", flights.get(0).getId());
    }

    @Test
    void searchFlights_excludesSoldOutFlights() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS", DEPARTURE_DATE, 1
        );

        assertFalse(
                flights.stream().anyMatch(
                        flight -> flight.getId().equals("FL567")
                )
        );
    }

    @Test
    void searchFlights_returnsEmptyListWhenNoFlightsMatch() {
        List<Flight> flights = flightService.searchFlights(
                "MUC", "LIS", DEPARTURE_DATE, 100
        );

        assertTrue(flights.isEmpty());
    }

    @Test
    void searchFlights_acceptsLowercaseAirportCodes() {
        List<Flight> flights = flightService.searchFlights(
                "muc", "lis", DEPARTURE_DATE, 2
        );

        assertEquals(2, flights.size());
    }

//    @Test
//    void searchFlights_rejectsInvalidPassengerCount() {
//        assertThrows(
//                InvalidRequestException.class,
//                () -> flightService.searchFlights(
//                        "MUC", "LIS", DEPARTURE_DATE, 0
//                )
//        );
//    }

//    @Test
//    void searchFlights_rejectsInvalidAirportCode() {
//        assertThrows(
//                InvalidRequestException.class,
//                () -> flightService.searchFlights(
//                        "MUNICH", "LIS", DEPARTURE_DATE, 1
//                )
//        );
//    }

    @Test
    void searchFlights_rejectsIdenticalOriginAndDestination() {
        assertThrows(
                InvalidRequestException.class,
                () -> flightService.searchFlights(
                        "MUC", "MUC", DEPARTURE_DATE, 1
                )
        );
    }

    @Test
    void getFlightById_returnsExistingFlight() {
        Flight flight = flightService.getFlightById("FL123");

        assertEquals("FL123", flight.getId());
        assertEquals("LH1790", flight.getFlightNumber());
        assertEquals("MUC", flight.getOrigin());
        assertEquals("LIS", flight.getDestination());
        assertEquals(5, flight.getAvailableSeats());
    }

    @Test
    void getFlightById_throwsExceptionWhenFlightDoesNotExist() {
        assertThrows(
                FlightNotFoundException.class,
                () -> flightService.getFlightById("FL999")
        );
    }
}