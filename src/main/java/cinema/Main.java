package cinema;

import java.time.Duration;
import java.util.Optional;
import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        CinemaHall hall = new CinemaHall(10, 10);
        BookingService service = new BookingService(hall, Duration.ofSeconds(1));
        User user1 = new User(1, "Dima");
        User user2 = new User(2, "Kolya");

        Optional<Booking> b1 = service.reserve(user1, List.of(new Seat(5, 4), new Seat(5, 5)));
        long b1Id = b1.orElseThrow().getId();
        service.printHall();
        if (service.confirmPayment(b1Id)) {
            System.out.println("OK 1");
        }
        service.printHall();

        Optional<Booking> b2 = service.reserve(user2, List.of(new Seat(1, 1)));
        long b2Id = b2.orElseThrow().getId();

        Optional<Booking> b4 = service.reserve(user1, List.of(new Seat(5, 5), new Seat(5, 6)));
        if (b4.isEmpty()) {
            System.out.println("OK 2");
        }

        Thread.sleep(1500);
        boolean confirmB2 = service.confirmPayment(b2Id);

        if (!confirmB2) {
            System.out.println("OK 3");
        }

        Optional<Booking> b3 = service.reserve(user1, List.of(new Seat(1,1)));
        if (b3.isPresent()) {
            System.out.println("OK 4");
        }

        service.printHall();

        System.out.println(service.getStats());
    }
}