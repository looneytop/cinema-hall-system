package cinema;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class BookingService implements AutoCloseable {
    private final CinemaHall hall;
    private final Duration holdTimeOut;
    private final Clock clock;
    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final AtomicLong nextBookingId = new AtomicLong(1);
    private final BookingStats stats = new BookingStats();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("booking-expiration").factory());

    public BookingService(CinemaHall hall, Duration holdTimeOut) {
        this(hall, holdTimeOut, Clock.systemUTC());
        scheduler.scheduleWithFixedDelay(this::expireBookings, 100, 100, TimeUnit.MILLISECONDS);
    }

    BookingService(CinemaHall hall, Duration holdTimeOut, Clock clock) {
        if (hall == null || holdTimeOut == null || !holdTimeOut.isPositive() || clock == null) {
            throw new IllegalArgumentException("Invalid hall, holdTimeOut or clock");
        }
        this.hall = hall;
        this.holdTimeOut = holdTimeOut;
        this.clock = clock;
    }

    public Optional<Booking> reserve(User user, List<Seat> seats) {
        if (user == null || seats == null || seats.isEmpty()) {
            throw new IllegalArgumentException("User and seats must not be null or empty");
        }

        List<Seat> sortedSeats = new ArrayList<>(seats);
        for (Seat s : sortedSeats) {
            if (!hall.isValid(s)) {
                throw new IllegalArgumentException("Invalid seat: " + s);
            }
        }
        sortedSeats.sort(null);

        for (int i = 1; i < sortedSeats.size(); ++i) {
            Seat prev = sortedSeats.get(i - 1);
            Seat curr = sortedSeats.get(i);

            if (prev.row() != curr.row() || prev.col() != curr.col() - 1) {
                throw new IllegalArgumentException("Seats must be neighbours");
            }
        }

        int row = sortedSeats.getFirst().row();
        hall.lockRow(row);
        try {
            Instant now = clock.instant();
            for (Seat seat : sortedSeats) {
                Booking existing = hall.getBooking(seat);
                if (existing != null && !expireBooking(existing, now)) {
                    stats.recordFailedReservation();
                    return Optional.empty();
                }
            }

            Booking newBooking = new Booking(nextBookingId.getAndIncrement(), user.id(),
                    sortedSeats, now.plus(holdTimeOut));
            hall.occupy(newBooking);
            bookings.put(newBooking.getId(), newBooking);
            stats.recordSuccessfulReservation();

            return Optional.of(newBooking);
        } finally {
            hall.unlockRow(row);
        }
    }

    public boolean confirmPayment(long bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            stats.recordFailedPayment();
            return false;
        }

        int row = booking.getSeats().getFirst().row();
        hall.lockRow(row);
        try {
            if (booking.getStatus() != BookingStatus.PENDING_PAYMENT
                    || expireBooking(booking, clock.instant())) {
                stats.recordFailedPayment();
                return false;
            }

            booking.markPaid();
            stats.recordSuccessfulPayment();
            return true;
        } finally {
            hall.unlockRow(row);
        }
    }

    public void expireBookings() {
        Instant now = clock.instant();
        for (Booking booking : bookings.values()) {
            if (!booking.isExpired(now)) {
                continue;
            }

            int row = booking.getSeats().getFirst().row();
            hall.lockRow(row);
            try {
                expireBooking(booking, clock.instant());
            } finally {
                hall.unlockRow(row);
            }
        }
    }

    private boolean expireBooking(Booking booking, Instant now) {
        if (!booking.isExpired(now)) {
            return false;
        }

        booking.markExpired();
        hall.release(booking);
        stats.recordExpiredBooking();
        return true;
    }

    public void printHall() {
        hall.print();
    }

    public BookingStats getStats() {
        return stats;
    }

    @Override
    public void close() {
        scheduler.close();
    }
}
