package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.Room;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.domain.exceptions.RoomNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import com.bookinada.hotel_service.repository.RoomRepository;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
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
}
