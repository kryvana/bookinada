package com.bookinada.hotel_service.domain;

import java.util.List;

public class RoomAvailability {

    private RoomAvailability() {}

    public static boolean isFree(Room room, DateRange stay, List<Reservation> existing) {
        return existing.stream().noneMatch(r -> r.isForRoom(room) && r.overlaps(stay));
    }

    public static List<Room> freeRooms(List<Room> rooms, DateRange stay, int numGuests, List<Reservation> existing) {
        return rooms.stream()
                .filter(r -> r.canAccommodate(numGuests))
                .filter(r -> isFree(r, stay, existing))
                .toList();
    }
}
