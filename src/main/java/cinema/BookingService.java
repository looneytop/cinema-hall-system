package cinema;


import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookingService {
    private final CinemaHall hall;
    private final Duration holdTimeOut;
    private final Map<Long, Booking> bookings = new HashMap<>();
    private long nextBookingId = 1;
    private final BookingStats stats = new BookingStats();

    public BookingService(CinemaHall hall, Duration holdTimeOut) {
        if (hall == null || holdTimeOut == null || !holdTimeOut.isPositive()) {
            throw new IllegalArgumentException("Invalid hall or holdTimeOut");
        }
        this.hall = hall;
        this.holdTimeOut = holdTimeOut;
    }

    public Optional<Booking> reserve(User user, List<Seat> seats) {
        if (user == null || seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("User and seats must not be null or empty");
        }
        for (Seat s : seats) {
            if (!hall.isValid(s)) {
                throw new IllegalArgumentException("Invalid seat: " + s);
            }
        }

        List<Seat> sortedSeats = seats.stream().sorted().toList();
        Instant now = Instant.now();
        for (int i = 1; i < sortedSeats.size(); ++i) {
            Seat prev = sortedSeats.get(i - 1);
            Seat curr = sortedSeats.get(i);

            if (prev.row() != curr.row() || prev.col() != curr.col() - 1) {
                throw new IllegalArgumentException("Seats must be neighbours");
            }
        }

        for (Seat seat : sortedSeats) {
            Booking existing = hall.getBooking(seat);
            if (existing != null) {
                if (existing.isExpired(now)) {
                    existing.markExpired();
                    hall.release(existing);
                    stats.recordExpiredBooking();
                } else {
                    stats.recordFailedReservation();
                    return Optional.empty();
                }
            }
        }

        Booking newBooking = new Booking(nextBookingId++, user.id(), sortedSeats,
                now.plus(holdTimeOut));
        hall.occupy(newBooking);
        bookings.put(newBooking.getId(), newBooking);
        stats.recordSuccessfulReservation();

        return Optional.of(newBooking);
    }

    public boolean confirmPayment(long bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null || booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            stats.recordFailedPayment();
            return false;
        }
        if (booking.isExpired(Instant.now())) {
            booking.markExpired();
            hall.release(booking);
            stats.recordExpiredBooking();
            stats.recordFailedPayment();
            return false;
        }

        booking.markPaid();
        stats.recordSuccessfulPayment();
        return true;
    }

    public void printHall() {
        hall.print();
    }

    public BookingStats getStats() {
        return stats;
    }


}