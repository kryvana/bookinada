package com.bookinada.hotel_service.domain;

import java.util.List;

public class RoomAvailability {

    private RoomAvailability() {}
    public static boolean isFree(Room room, DateRange stay, List<Reservation> existing) {
        return existing.stream().noneMatch(r -> r.isForRoom(room) && r.overlaps(stay));
    }
    public static boolean freeRooms(List<Room> rooms, DateRange stay, List<Reservation> existing) {
        return rooms.stream().allMatch(r -> isFree(r, stay, existing));
    }
}
