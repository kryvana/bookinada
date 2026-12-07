package com.bookinada.hotel_service.domain;

import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;

import java.math.BigDecimal;

public class Reservation {
    private final String id;
    private final String hotelId;
    private final String roomId;
    private final DateRange stay;
    private final int numberOfGuests;
    private final GuestDetails guestDetails;
    private final BigDecimal totalPrice;

    private Reservation(String id, String hotelId, String roomId, DateRange stay, GuestDetails guestDetails, int numberOfGuests, BigDecimal totalPrice) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Reservation ID must not be blank");
        }
        if (hotelId == null || hotelId.isBlank()) {
            throw new IllegalArgumentException("Hotel ID must not be blank");
        }
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Room ID must not be blank");
        }
        if (stay == null) {
            throw new IllegalArgumentException("Stay must not be null");
        }
        if (guestDetails == null) {
            throw new InvalidRequestException("Guest details must not be null");
        }
        if (numberOfGuests < 1) {
            throw new InvalidRequestException("Number of guests must be greater than 0");
        }
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total price must not be negative");
        }
        this.id = id;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.stay = stay;
        this.guestDetails = guestDetails;
        this.numberOfGuests = numberOfGuests;
        this.totalPrice = totalPrice;
    }

    public static Reservation create(String id, Room room, DateRange stay, int numGuests, GuestDetails guest) {
        if (room == null) {
            throw new IllegalArgumentException("Room must not be null");
        }
        if (stay == null) {
            throw new IllegalArgumentException("Stay must not be null");
        }
        if (!room.canAccommodate(numGuests)) {
            throw new CapacityExceededException("Room " + room.getId() + " does not have enough capacity for " + numGuests + " guests");
        }
        return new Reservation(id, room.getHotelId(), room.getId(), stay, guest, numGuests, room.priceFor(stay));
    }

    public boolean overlaps(DateRange other) {
        return stay.overlaps(other);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Reservation other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public boolean isForRoom(Room room) {
        return roomId.equals(room.getId()) && hotelId.equals(room.getHotelId());
    }

    public String getId() {
        return id;
    }

    public String getHotelId() {
        return hotelId;
    }

    public String getRoomId() {
        return roomId;
    }

    public DateRange getStay() {
        return stay;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public GuestDetails getGuestDetails() {
        return guestDetails;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
}
