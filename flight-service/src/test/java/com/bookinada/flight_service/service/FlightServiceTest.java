package com.bookinada.flight_service.service;

import com.bookinada.flight_service.domain.Flight;
import com.bookinada.flight_service.exception.FlightNotFoundException;
import com.bookinada.flight_service.exception.InvalidRequestException;
import com.bookinada.flight_service.repository.FlightRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {
@InjectMocks
    private FlightService flightService;
@Mock
private FlightRepository flightRepository;

    private static final LocalDate DEPARTURE_DATE =
            LocalDate.of(2026, 12, 20);

//    @BeforeEach
//    void setUp() {
//        FlightRepository flightRepository =
//                new FlightRepository();
//
//        flightService = new FlightService(flightRepository);
//    }
private static Flight flight(String id, String origin, String destination,
                             String departureTime, int freeSeats) {
    List<String> seats = IntStream.rangeClosed(1, freeSeats).mapToObj(i -> i + "A").toList();
    OffsetDateTime departure = OffsetDateTime.parse(departureTime);
    return new Flight(id, "XX" + id, origin, destination,
            departure, departure.plusHours(2), new BigDecimal("100.00"), seats);
}
    private static List<Flight> testFlights() {
        return List.of(
                flight("FL123", "MUC", "LIS", "2026-12-20T10:00:00+01:00", 5),
                flight("FL234", "MUC", "LIS", "2026-12-20T15:00:00+01:00", 10),
                flight("FL345", "MUC", "MAD", "2026-12-20T09:00:00+01:00", 3),
                flight("FL456", "MUC", "LIS", "2026-12-21T10:00:00+01:00", 2),
                flight("FL567", "MUC", "LIS", "2026-12-20T18:00:00+01:00", 0)
        );
    }

    @Test
    void searchFlights_returnsMatchingFlights() {
        when(flightRepository.findAll()).thenReturn(testFlights());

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
    void searchFlights_returnsOnlyFlightsMatchingEveryCriterion() {
        when(flightRepository.findAll()).thenReturn(List.of(
                flight("F2", "MUC", "LIS", "2026-12-20T15:00:00+01:00", 3),   // match
                flight("F1", "MUC", "LIS", "2026-12-20T10:00:00+01:00", 2),   // match
                flight("F3", "BER", "LIS", "2026-12-20T10:00:00+01:00", 5),   // wrong origin
                flight("F4", "MUC", "MAD", "2026-12-20T10:00:00+01:00", 5),   // wrong destination
                flight("F5", "MUC", "LIS", "2026-12-21T10:00:00+01:00", 5),   // wrong date
                flight("F6", "MUC", "LIS", "2026-12-20T18:00:00+01:00", 1)    // too few seats
        ));

        List<Flight> result = flightService.searchFlights("MUC", "LIS", DEPARTURE_DATE, 2);

        assertEquals(List.of("F1", "F2"), result.stream().map(Flight::getId).toList()); // also checks sorting
    }
//    @Test
//    void searchFlights_filtersByOrigin() {
//        List<Flight> flights = flightService.searchFlights(
//                "BER", "LIS", DEPARTURE_DATE, 1
//        );
//
//        assertTrue(flights.isEmpty());
//    }
//
//    @Test
//    void searchFlights_filtersByDestination() {
//        List<Flight> flights = flightService.searchFlights(
//                "MUC", "MAD", DEPARTURE_DATE, 1
//        );
//
//        assertEquals(1, flights.size());
//        assertEquals("FL345", flights.get(0).getId());
//    }
//
//    @Test
//    void searchFlights_filtersByDepartureDate() {
//        List<Flight> flights = flightService.searchFlights(
//                "MUC", "LIS",
//                LocalDate.of(2026, 12, 21), 1
//        );
//
//        assertEquals(1, flights.size());
//        assertEquals("FL456", flights.get(0).getId());
//    }
//
//    @Test
//    void searchFlights_filtersByAvailableSeats() {
//        List<Flight> flights = flightService.searchFlights(
//                "MUC", "LIS", DEPARTURE_DATE, 6
//        );
//
//        assertEquals(1, flights.size());
//        assertEquals("FL234", flights.get(0).getId());
//    }
//
//    @Test
//    void searchFlights_excludesSoldOutFlights() {
//        List<Flight> flights = flightService.searchFlights(
//                "MUC", "LIS", DEPARTURE_DATE, 1
//        );
//
//        assertFalse(
//                flights.stream().anyMatch(
//                        flight -> flight.getId().equals("FL567")
//                )
//        );
//    }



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


}