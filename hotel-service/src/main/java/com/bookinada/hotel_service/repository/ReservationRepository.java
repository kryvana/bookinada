package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.DateRange;
import com.bookinada.hotel_service.domain.Reservation;

import java.util.List;
import java.util.UUID;

public interface ReservationRepository {

    void save(Reservation reservation);

    List<Reservation> findByHotelId(UUID hotelId);

    List<Reservation> findByRoomId(UUID roomId);

    List<Reservation> findOverlapping(List<UUID> roomIds, DateRange stay);
}
