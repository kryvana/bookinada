package com.bookinada.hotel_service.service_test;

import com.bookinada.hotel_service.domain.Hotel;
import com.bookinada.hotel_service.domain.exceptions.HotelNotFoundException;
import com.bookinada.hotel_service.repository.HotelRepository;
import com.bookinada.hotel_service.service.HotelService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    private static final UUID HOTEL_ID = UUID.fromString("3f2b8c1e-7a4d-4e9b-9c21-5d8e6f0a1b23");

    @Mock
    private HotelRepository hotelRepository;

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
}
