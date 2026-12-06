package cinema;

import java.util.List;
import java.time.Instant;

public class Booking {
    private final long id;
    private final long userId;
    private final List<Seat> seats;
    private final Instant expiresAt;
    private BookingStatus status = BookingStatus.PENDING_PAYMENT;

    public Booking(long id, long userId, List<Seat> seats, Instant expiresAt) {
        this.id = id;
        this.userId = userId;
        this.seats = List.copyOf(seats);
        this.expiresAt = expiresAt;
    }

    public void markExpired() {
        if (status != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Invalid BookingStatus");
        }
        status = BookingStatus.EXPIRED;
    }
    public void markPaid() {
        if (status != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Invalid BookingStatus");
        }
        status = BookingStatus.PAID;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public boolean isExpired(Instant now) {
        return status == BookingStatus.PENDING_PAYMENT && now.isAfter(expiresAt);
    }
}