package com.bookinada.flight_service.repository;

import com.bookinada.flight_service.domain.Flight;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class FlightRepository {

    private final Map<String, Flight> flights =
            new ConcurrentHashMap<>();

    public FlightRepository() {
        initializeSampleData();
    }

    public List<Flight> findAll() {
        return new ArrayList<>(flights.values());
    }

    public Optional<Flight> findById(String id) {
        return Optional.ofNullable(flights.get(id));
    }

    public Flight save(Flight flight) {
        flights.put(flight.getId(), flight);
        return flight;
    }

    private void initializeSampleData() {

        save(new Flight(
                "FL123",
                "LH1790",
                "MUC",
                "LIS",
                OffsetDateTime.parse("2026-12-20T10:00:00+01:00"),
                OffsetDateTime.parse("2026-12-20T12:15:00+00:00"),
                new BigDecimal("400.00"),
                List.of("13A", "13B", "13C", "14A", "14B")
        ));

        save(new Flight(
                "FL234",
                "TP553",
                "MUC",
                "LIS",
                OffsetDateTime.parse("2026-12-20T15:00:00+01:00"),
                OffsetDateTime.parse("2026-12-20T17:15:00+00:00"),
                new BigDecimal("450.00"),
                List.of(
                        "10A", "10B", "10C",
                        "11A", "11B", "11C",
                        "12A", "12B", "12C", "13A"
                )
        ));

        save(new Flight(
                "FL345",
                "LH1800",
                "MUC",
                "MAD",
                OffsetDateTime.parse("2026-12-20T09:00:00+01:00"),
                OffsetDateTime.parse("2026-12-20T11:45:00+01:00"),
                new BigDecimal("250.00"),
                List.of("15A", "15B", "15C")
        ));

        save(new Flight(
                "FL456",
                "LH1790",
                "MUC",
                "LIS",
                OffsetDateTime.parse("2026-12-21T10:00:00+01:00"),
                OffsetDateTime.parse("2026-12-21T12:15:00+00:00"),
                new BigDecimal("420.00"),
                List.of("16A", "16B")
        ));

        save(new Flight(
                "FL567",
                "TP555",
                "MUC",
                "LIS",
                OffsetDateTime.parse("2026-12-20T18:00:00+01:00"),
                OffsetDateTime.parse("2026-12-20T20:15:00+00:00"),
                new BigDecimal("380.00"),
                List.of()
        ));
    }
}
