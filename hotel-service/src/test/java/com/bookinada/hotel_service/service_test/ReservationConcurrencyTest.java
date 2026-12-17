package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.exceptions.RoomUnavailableException;
import com.bookinada.hotel_service.repository.InMemoryHotelRepository;
import com.bookinada.hotel_service.repository.InMemoryReservationRepository;
import com.bookinada.hotel_service.repository.InMemoryRoomRepository;
import com.bookinada.hotel_service.service.HotelService;
import com.bookinada.hotel_service.service.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.bookinada.hotel_service.repository.InMemoryHotelRepository.LISBON_AVENIDA_HOTEL;
import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.AVENIDA_DOUBLE_DELUXE;
import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.AVENIDA_FAMILY;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Many threads book at the same moment, against the real in-memory repositories.
 * Race conditions do not show up every run, so each test is repeated.
 */
class ReservationConcurrencyTest {

    private static final int THREADS = 20;
    private static final DateRange JAN_5_7 = new DateRange(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 7));
    private static final GuestDetails JANE = new GuestDetails("Jane", "Doe");

    private ReservationService reservationService;
    private InMemoryReservationRepository reservations;

    @BeforeEach
    void setUp() {
        var rooms = new InMemoryRoomRepository();
        reservations = new InMemoryReservationRepository();
        var hotelService = new HotelService(new InMemoryHotelRepository(), rooms, reservations);
        reservationService = new ReservationService(reservations, hotelService);
    }

    /** Starts all tasks at the same instant and returns how many succeeded. */
    private int runAtOnce(List<Runnable> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (Runnable task : tasks) {
            results.add(pool.submit(() -> {
                start.await();                       // every thread waits here...
                try {
                    task.run();
                    return true;
                } catch (RoomUnavailableException e) {
                    return false;
                }
            }));
        }
        start.countDown();                           // ...and all are released together
        int succeeded = 0;
        for (Future<Boolean> result : results) {
            if (result.get(10, TimeUnit.SECONDS)) succeeded++;
        }
        pool.shutdown();
        return succeeded;
    }

    private Runnable book(UUID roomId) {
        return () -> reservationService.createReservation(UUID.randomUUID(), LISBON_AVENIDA_HOTEL, roomId, JAN_5_7, JANE, 1);
    }

    @RepeatedTest(20)
    void manyParallelRequestsForSameRoomAndDates_exactlyOneSucceeds() throws Exception {
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) tasks.add(book(AVENIDA_DOUBLE_DELUXE));

        int succeeded = runAtOnce(tasks);

        assertEquals(1, succeeded);
        assertEquals(1, reservations.findByRoomId(AVENIDA_DOUBLE_DELUXE).size());
    }

    @RepeatedTest(5)
    void parallelRequestsForDifferentRooms_allSucceed() throws Exception {
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < THREADS / 2; i++) {
            tasks.add(book(AVENIDA_DOUBLE_DELUXE));
            tasks.add(book(AVENIDA_FAMILY));
        }

        int succeeded = runAtOnce(tasks);

        // One per room: the lock of one room never blocks a booking of the other.
        assertEquals(2, succeeded);
        List<Reservation> family = reservations.findByRoomId(AVENIDA_FAMILY);
        assertEquals(1, family.size());
    }
}
