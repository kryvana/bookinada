package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.GuestDetails;

import java.time.LocalDate;

public record ReservationRequest(LocalDate checkIn, LocalDate checkOut, GuestDetails guestDetails, Integer numGuests) {

}
