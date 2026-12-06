package cinema;

import java.util.concurrent.atomic.AtomicLong;

public class BookingStats {
    private final AtomicLong successfulReservations = new AtomicLong();
    private final AtomicLong failedReservations = new AtomicLong();
    private final AtomicLong successfulPayments = new AtomicLong();
    private final AtomicLong failedPayments = new AtomicLong();
    private final AtomicLong expiredBookings = new AtomicLong();

    public void recordSuccessfulReservation() {
        successfulReservations.incrementAndGet();
    }

    public void recordFailedReservation() {
        failedReservations.incrementAndGet();
    }

    public void recordSuccessfulPayment() {
        successfulPayments.incrementAndGet();
    }

    public void recordFailedPayment() {
        failedPayments.incrementAndGet();
    }

    public void recordExpiredBooking() {
        expiredBookings.incrementAndGet();
    }

    public long getSuccessfulReservations() {
        return successfulReservations.get();
    }

    public long getFailedReservations() {
        return failedReservations.get();
    }

    public long getSuccessfulPayments() {
        return successfulPayments.get();
    }

    public long getFailedPayments() {
        return failedPayments.get();
    }

    public long getExpiredBookings() {
        return expiredBookings.get();
    }

    @Override
    public String toString() {
        return "BookingStats{" +
                "successfulReservations=" + successfulReservations.get() +
                ", failedReservations=" + failedReservations.get() +
                ", successfulPayments=" + successfulPayments.get() +
                ", failedPayments=" + failedPayments.get() +
                ", expiredBookings=" + expiredBookings.get() +
                '}';
    }
}