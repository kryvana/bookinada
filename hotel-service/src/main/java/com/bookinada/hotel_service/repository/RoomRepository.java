package com.bookinada.hotel_service.repository;

import com.bookinada.hotel_service.domain.Room;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepository {

    Optional<Room> findById(UUID id);

    List<Room> findByHotelId(UUID hotelId);

    List<Room> findByHotelIdsAndCapacity(Collection<UUID> hotelIds, int numGuests);
}
