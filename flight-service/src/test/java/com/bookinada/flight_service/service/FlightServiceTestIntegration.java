package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FlightServiceTestIntegration {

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
    @Test
    void searchFlights_rejectsIdenticalOriginAndDestination() {
        assertThrows(
                com.bookinada.flight_service.exception.InvalidRequestException.class,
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
                com.bookinada.flight_service.exception.FlightNotFoundException.class,
                () -> flightService.getFlightById("FL999")
        );
    }
}
