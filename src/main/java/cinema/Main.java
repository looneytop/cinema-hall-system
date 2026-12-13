package cinema;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        User user1 = new User(1, "Dima");
        User user2 = new User(2, "Kolya");

        try (ExecutorService users = Executors.newFixedThreadPool(2)) {
            showReservations("Same seats", users, user1, user2,
                    List.of(new Seat(5, 4), new Seat(5, 5)),
                    List.of(new Seat(5, 4), new Seat(5, 5)));

            showReservations("Overlapping seats", users, user1, user2,
                    List.of(new Seat(5, 4), new Seat(5, 5)),
                    List.of(new Seat(5, 5), new Seat(5, 6)));

            showReservations("Different rows", users, user1, user2,
                    List.of(new Seat(5, 4), new Seat(5, 5)),
                    List.of(new Seat(7, 0), new Seat(7, 1)));

            showAutomaticExpiration(user1, user2);
            showPaymentRace(users, user1);
        }
    }

    private static void showReservations(String title, ExecutorService users,
                                         User user1, User user2, List<Seat> seats1, List<Seat> seats2)
            throws InterruptedException, ExecutionException {
        System.out.println(title);
        try (BookingService service = new BookingService(new CinemaHall(10, 10), Duration.ofSeconds(5))) {
            runTogether(users, () -> reserveAndPay(service, user1, seats1),
                    () -> reserveAndPay(service, user2, seats2));
            printResult(service);
        }
    }

    private static void reserveAndPay(BookingService service, User user, List<Seat> seats) {
        var result = service.reserve(user, seats);
        if (result.isEmpty()) {
            System.out.println(user.name() + " could not reserve " + seats);
            return;
        }

        long bookingId = result.get().getId();
        boolean paid = service.confirmPayment(bookingId);
        System.out.println(user.name() + " reserved " + seats + ", paid=" + paid);
    }

    private static void showAutomaticExpiration(User user1, User user2)
            throws InterruptedException {
        System.out.println("Automatic expiration");
        try (BookingService service = new BookingService(new CinemaHall(10, 10), Duration.ofMillis(300))) {
            List<Seat> seats = List.of(new Seat(1, 1));
            Booking booking = service.reserve(user1, seats).orElseThrow();

            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (booking.getStatus() == BookingStatus.PENDING_PAYMENT && System.nanoTime() - deadline < 0) {
                Thread.sleep(10);
            }
            if (booking.getStatus() != BookingStatus.EXPIRED) {
                throw new IllegalStateException("Booking did not expire automatically");
            }

            System.out.println(user1.name() + " booking status=" + booking.getStatus());
            reserveAndPay(service, user2, seats);
            printResult(service);
        }
    }

    private static void showPaymentRace(ExecutorService users, User user)
            throws InterruptedException, ExecutionException {
        System.out.println("Payment and expiration");
        try (BookingService service = new BookingService(new CinemaHall(10, 10), Duration.ofMillis(300))) {
            Booking booking = service.reserve(user, List.of(new Seat(2, 2))).orElseThrow();

            Duration delay = Duration.between(Instant.now(), booking.getExpiresAt());
            if (delay.isPositive()) {
                Thread.sleep(delay);
            }

            runTogether(users, () -> {
                boolean paid = service.confirmPayment(booking.getId());
                System.out.println("Payment accepted=" + paid);
            }, service::expireBookings);
            System.out.println("Booking status=" + booking.getStatus());
            printResult(service);
        }
    }

    private static void runTogether(ExecutorService users, Runnable first, Runnable second)
            throws InterruptedException, ExecutionException {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        Future<?> firstResult = users.submit(() -> {
            ready.countDown();
            start.await();
            first.run();
            return null;
        });
        Future<?> secondResult = users.submit(() -> {
            ready.countDown();
            start.await();
            second.run();
            return null;
        });

        try {
            ready.await();
        } finally {
            start.countDown();
        }
        firstResult.get();
        secondResult.get();
    }

    private static void printResult(BookingService service) {
        service.printHall();
        System.out.println(service.getStats());
        System.out.println();
    }
}
