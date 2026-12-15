package com.bookinada.hotel_service.controller;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;
import com.bookinada.hotel_service.service.HotelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels/{hotelId}")
    public HotelResponse getHotel(@PathVariable UUID hotelId) {
        return HotelResponse.from(hotelService.getHotel(hotelId));
    }

    @GetMapping("/hotels")
    public List<HotelResponse> getAvailableHotels(@RequestParam String location,
                                                  @RequestParam LocalDate checkIn,
                                                  @RequestParam LocalDate checkOut,
                                                  @RequestParam Integer numGuests) {
        DateRange stay = DateRange.toStay(checkIn, checkOut);
        if (numGuests < 1) {
            throw new InvalidRequestException("Number of guests must be greater than 0");
        }

        return hotelService.getAvailableHotels(location.trim(), stay, numGuests).stream()
                .map(HotelResponse::from)
                .toList();
    }
}