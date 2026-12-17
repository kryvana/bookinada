package com.bookinada.hotel_service.domain;

import com.bookinada.hotel_service.domain.exceptions.CapacityExceededException;
import com.bookinada.hotel_service.domain.exceptions.InvalidRequestException;

import java.math.BigDecimal;
import java.util.UUID;

public class Reservation {
    private final UUID id;
    private final UUID userId;
    private final UUID hotelId;
    private final UUID roomId;
    private final DateRange stay;
    private final int numberOfGuests;
    private final GuestDetails guestDetails;
    private final BigDecimal totalPrice;

    private Reservation(UUID id, UUID userId, UUID hotelId, UUID roomId, DateRange stay, GuestDetails guestDetails, int numberOfGuests, BigDecimal totalPrice) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID must not be null");
        }
        if (userId == null) {
            throw new IllegalArgumentException("User ID must not be null");
        }
        if (hotelId == null) {
            throw new IllegalArgumentException("Hotel ID must not be null");
        }
        if (roomId == null) {
            throw new IllegalArgumentException("Room ID must not be null");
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
        this.userId = userId;
        this.hotelId = hotelId;
        this.roomId = roomId;
        this.stay = stay;
        this.guestDetails = guestDetails;
        this.numberOfGuests = numberOfGuests;
        this.totalPrice = totalPrice;
    }

    public static Reservation create(UUID id, UUID userId, Room room, DateRange stay, int numGuests, GuestDetails guest) {
        if (room == null) {
            throw new IllegalArgumentException("Room must not be null");
        }
        if (stay == null) {
            throw new IllegalArgumentException("Stay must not be null");
        }
        if (!room.canAccommodate(numGuests)) {
            throw new CapacityExceededException("Room " + room.getId() + " does not have enough capacity for " + numGuests + " guests");
        }
        return new Reservation(id, userId, room.getHotelId(), room.getId(), stay, guest, numGuests, room.priceFor(stay));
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
        return roomId.equals(room.getId());
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getHotelId() {
        return hotelId;
    }

    public UUID getRoomId() {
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
