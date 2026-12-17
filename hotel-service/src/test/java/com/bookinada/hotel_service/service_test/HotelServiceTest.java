package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.Reservation;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import com.bookinada.hotel_service.repository.ReservationRepository;
import com.bookinada.hotel_service.repository.RoomRepository;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");
    private static final UUID OTHER_HOTEL_ID = UUID.fromString("0f8c1a2b-0000-4000-8000-000000000001");
    private static final UUID ROOM_ID = UUID.fromString("8a1c4e2f-3b6d-4f7a-8e90-1c2d3e4f5a6b");

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private HotelService hotelService;

    @Test
    void findById_existingHotel_returnsIt() {
        // Arrange
        Hotel hotel = new Hotel(HOTEL_ID, "Hotel Avenida", "Lisbon");
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(Optional.of(hotel));

        // Act
        Hotel result = hotelService.getHotel(HOTEL_ID);

        // Assert
        assertSame(hotel, result);
        verify(hotelRepository).findById(HOTEL_ID);
    }

    @Test
    void findById_missingHotel_throwsHotelNotFoundWithIdInMessage() {
        // Arrange
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(Optional.empty());

        // Act
        HotelNotFoundException ex = assertThrows(HotelNotFoundException.class,
                () -> hotelService.getHotel(HOTEL_ID));

        // Assert
        assertEquals("HOTEL_NOT_FOUND", ex.getCode());
        assertTrue(ex.getMessage().contains(HOTEL_ID.toString()));
    }

    // ---------- getRoom ----------

    private void hotelExists() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(Optional.of(new Hotel(HOTEL_ID, "Hotel Avenida", "Lisbon")));
    }

    private static Room roomOf(UUID hotelId) {
        return new Room(ROOM_ID, hotelId, "Double Deluxe", 2, new BigDecimal("120.00"));
    }

    @Test
    void getRoom_roomOfThatHotel_returnsIt() {
        // Arrange
        hotelExists();
        Room room = roomOf(HOTEL_ID);
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(room));

        // Act
        Room result = hotelService.getRoom(HOTEL_ID, ROOM_ID);

        // Assert
        assertSame(room, result);
    }

    @Test
    void getRoom_unknownHotel_throwsHotelNotFoundWithoutLookingUpRoom() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> hotelService.getRoom(HOTEL_ID, ROOM_ID));
        verifyNoInteractions(roomRepository);
    }

    @Test
    void getRoom_unknownRoom_throwsRoomNotFound() {
        hotelExists();
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.empty());

        RoomNotFoundException ex = assertThrows(RoomNotFoundException.class,
                () -> hotelService.getRoom(HOTEL_ID, ROOM_ID));

        assertEquals("ROOM_NOT_FOUND", ex.getCode());
        assertTrue(ex.getMessage().contains(ROOM_ID.toString()));
    }

    @Test
    void getRoom_roomBelongsToOtherHotel_throwsRoomNotFound() {
        hotelExists();
        when(roomRepository.findById(ROOM_ID)).thenReturn(Optional.of(roomOf(OTHER_HOTEL_ID)));

        assertThrows(RoomNotFoundException.class, () -> hotelService.getRoom(HOTEL_ID, ROOM_ID));
    }

    // ---------- getRooms(hotelId, stay, numGuests) ----------

    private static final UUID SINGLE_ID = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000002");
    private static final UUID FAMILY_ID = UUID.fromString("1a2b3c4d-0000-4000-8000-000000000003");

    private final Room doubleRoom = new Room(ROOM_ID, HOTEL_ID, "Double Deluxe", 2, new BigDecimal("120.00"));
    private final Room single = new Room(SINGLE_ID, HOTEL_ID, "Single", 1, new BigDecimal("80.00"));
    private final Room family = new Room(FAMILY_ID, HOTEL_ID, "Family Room", 4, new BigDecimal("210.00"));

    private static DateRange dec(int fromDay, int toDay) {
        return new DateRange(LocalDate.of(2026, 12, fromDay), LocalDate.of(2026, 12, toDay));
    }

    private static Reservation booking(Room room, DateRange stay) {
        return Reservation.create(UUID.randomUUID(), UUID.randomUUID(), room, stay, 1, new GuestDetails("Jane", "Doe"));
    }

    /** Repositories may hand out immutable lists (List.of), so the service must not modify them. */
    private void hotelWithRooms() {
        hotelExists();
        when(roomRepository.findByHotelId(HOTEL_ID)).thenReturn(List.of(doubleRoom, single, family));
    }

    @Test
    void getRooms_noFilters_returnsAllRoomsOfTheHotel() {
        hotelWithRooms();

        List<Room> result = hotelService.getRooms(HOTEL_ID, null, null);

        assertEquals(List.of(doubleRoom, single, family), result);
    }

    @Test
    void getRooms_unknownHotel_throwsHotelNotFoundWithoutLoadingRooms() {
        when(hotelRepository.findById(HOTEL_ID)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> hotelService.getRooms(HOTEL_ID, null, null));
        verifyNoInteractions(roomRepository, reservationRepository);
    }

    @Test
    void getRooms_hotelWithoutRooms_returnsEmptyListNotError() {
        // Contract: "200 (empty array if no rooms match)", so no exception here.
        hotelExists();
        when(roomRepository.findByHotelId(HOTEL_ID)).thenReturn(List.of());

        assertEquals(List.of(), hotelService.getRooms(HOTEL_ID, null, null));
    }

    @Test
    void getRooms_numGuests_keepsOnlyRoomsWithEnoughCapacity() {
        hotelWithRooms();

        assertEquals(List.of(doubleRoom, family), hotelService.getRooms(HOTEL_ID, null, 2));
    }

    @Test
    void getRooms_numGuestsAboveEveryCapacity_returnsEmptyList() {
        hotelWithRooms();

        assertEquals(List.of(), hotelService.getRooms(HOTEL_ID, null, 5));
    }

    @Test
    void getRooms_stay_excludesRoomWithOverlappingReservation() {
        hotelWithRooms();
        when(reservationRepository.findOverlapping(List.of(ROOM_ID, SINGLE_ID, FAMILY_ID), dec(20, 23)))
                .thenReturn(List.of(booking(doubleRoom, dec(22, 25))));

        assertEquals(List.of(single, family), hotelService.getRooms(HOTEL_ID, dec(20, 23), null));
    }

    @Test
    void getRooms_stayWithoutOverlaps_keepsAllRooms() {
        // Whether a booking overlaps (e.g. back-to-back stays) is decided by findOverlapping: see InMemoryReservationRepositoryTest.
        hotelWithRooms();
        when(reservationRepository.findOverlapping(any(), eq(dec(20, 23)))).thenReturn(List.of());

        assertEquals(List.of(doubleRoom, single, family), hotelService.getRooms(HOTEL_ID, dec(20, 23), null));
    }

    @Test
    void getRooms_withoutStay_doesNotQueryReservations() {
        hotelWithRooms();

        hotelService.getRooms(HOTEL_ID, null, 2);

        verifyNoInteractions(reservationRepository);
    }

    @Test
    void getRooms_stayAndNumGuests_appliesBothFilters() {
        hotelWithRooms();
        // Only rooms that fit 2 guests are checked for availability.
        when(reservationRepository.findOverlapping(List.of(ROOM_ID, FAMILY_ID), dec(20, 23)))
                .thenReturn(List.of(booking(family, dec(21, 22))));

        // single is too small, family is booked -> only the double room is left
        assertEquals(List.of(doubleRoom), hotelService.getRooms(HOTEL_ID, dec(20, 23), 2));
    }
}
