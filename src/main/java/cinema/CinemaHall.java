package cinema;

import java.util.List;

public class CinemaHall {
    private final int rows;
    private final int cols;
    private final Booking[][] grid;

    public CinemaHall(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Invalid rows or cols parameter");
        }

        this.rows = rows;
        this.cols = cols;
        this.grid = new Booking[rows][cols];
    }

    public boolean isValid(Seat seat) {
        return seat != null && seat.row() < rows && seat.col() < cols;
    }

    public Booking getBooking(Seat seat) {
        return grid[seat.row()][seat.col()];
    }

    public void occupy(Booking booking) {
        List<Seat> seats = booking.getSeats();
        for (var seat : seats) {
            grid[seat.row()][seat.col()] = booking;
        }
    }

    public void release(Booking booking) {
        List<Seat> seats = booking.getSeats();
        for (Seat s : seats) {
            if (grid[s.row()][s.col()] == booking) {
                grid[s.row()][s.col()] = null;
            }
        }
    }

    public void print() {
        for (int i = 0; i < rows; ++i) {
            for (int j = 0; j < cols; ++j) {
                if (grid[i][j] == null) {
                    System.out.print("_ ");
                } else if (grid[i][j].getStatus() == BookingStatus.PAID) {
                    System.out.print("X ");
                } else if (grid[i][j].getStatus() == BookingStatus.PENDING_PAYMENT) {
                    System.out.print("? ");
                } else {
                    System.out.print("_ ");
                }
            }
            System.out.println();
        }
    }

}