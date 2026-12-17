package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.GuestDetails;
import com.bookinada.hotel_service.domain.Reservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * JSON shape of the contract's HotelReservation schema.
 * userId is deliberately left out: it is internal (who booked) and not part of the contract.
 */
public record ReservationResponse(UUID reservationId, UUID hotelId, UUID roomId,
                                  LocalDate checkIn, LocalDate checkOut, int numGuests,
                                  GuestDetails guestDetails, BigDecimal totalPrice) {

    static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getHotelId(),
                reservation.getRoomId(),
                reservation.getStay().checkIn(),
                reservation.getStay().checkOut(),
                reservation.getNumberOfGuests(),
                reservation.getGuestDetails(),
                reservation.getTotalPrice());
    }
}
