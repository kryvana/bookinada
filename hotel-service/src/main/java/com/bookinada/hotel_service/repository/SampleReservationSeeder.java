package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.ALFAMA_DOUBLE;
import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.AVENIDA_DOUBLE_DELUXE;
import static com.bookinada.hotel_service.repository.InMemoryRoomRepository.THAMES_DOUBLE;

/**
 * Puts a few sample reservations into the in-memory store at startup, so availability
 * filtering can be seen in Bruno. Reservation.create needs real Room objects, so the seeder
 * reads them from the RoomRepository: the repositories themselves stay independent of each other.
 */
@Component
public class SampleReservationSeeder implements ApplicationRunner {

    // Fixed ids so Bruno can fetch them later (GET /reservations/{id}, Slice 3).
    public static final UUID AVENIDA_DOUBLE_DELUXE_DEC_20_23 = UUID.fromString("c7d9e1f3-5a2b-4c6d-9e8f-0a1b2c3d4e5f"); // = OpenAPI example id
    public static final UUID THAMES_DOUBLE_DEC_24_27 = UUID.fromString("2b3c4d5e-0000-4000-8000-000000000002");
    public static final UUID ALFAMA_DOUBLE_DEC_20_22 = UUID.fromString("2b3c4d5e-0000-4000-8000-000000000003");

    // Owner of the sample bookings. Real user ids will come from the login token once authentication exists.
    public static final UUID SAMPLE_USER = UUID.fromString("9d8c7b6a-0000-4000-8000-000000000001");

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public SampleReservationSeeder(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    // Spring calls this once at startup, after all beans exist.
    @Override
    public void run(ApplicationArguments args) {
        // Same dates as the OpenAPI examples: with the contract's example request, this room is taken.
        seed(AVENIDA_DOUBLE_DELUXE_DEC_20_23, AVENIDA_DOUBLE_DELUXE, dec(20), dec(23), 2, "Jane", "Doe");
        seed(THAMES_DOUBLE_DEC_24_27, THAMES_DOUBLE, dec(24), dec(27), 2, "John", "Smith");
        // Alfama has a single room, so this makes the whole hotel unavailable for 20-22 Dec (useful for search).
        seed(ALFAMA_DOUBLE_DEC_20_22, ALFAMA_DOUBLE, dec(20), dec(22), 1, "Maria", "Silva");
    }

    private void seed(UUID reservationId, UUID roomId, LocalDate checkIn, LocalDate checkOut,
                      int numGuests, String firstName, String lastName) {
        var room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalStateException("Sample room " + roomId + " is missing"));
        reservationRepository.save(Reservation.create(
                reservationId, SAMPLE_USER, room, new DateRange(checkIn, checkOut), numGuests, new GuestDetails(firstName, lastName)));
    }

    private static LocalDate dec(int day) {
        return LocalDate.of(2026, 12, day);
    }
}
