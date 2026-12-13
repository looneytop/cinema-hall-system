package cinema;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class CinemaHall {
    private final int rows;
    private final int cols;
    private final Booking[][] grid;
    private final ReentrantLock[] rowLocks;

    public CinemaHall(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Invalid rows or cols parameter");
        }

        this.rows = rows;
        this.cols = cols;
        this.grid = new Booking[rows][cols];
        this.rowLocks = new ReentrantLock[rows];

        for (int r = 0; r < rows; ++r) {
            rowLocks[r] = new ReentrantLock();
        }
    }

    public boolean isValid(Seat seat) {
        return seat != null && seat.row() < rows && seat.col() < cols;
    }

    Booking getBooking(Seat seat) {
        return grid[seat.row()][seat.col()];
    }

    void occupy(Booking booking) {
        List<Seat> seats = booking.getSeats();
        for (var seat : seats) {
            grid[seat.row()][seat.col()] = booking;
        }
    }

    void release(Booking booking) {
        List<Seat> seats = booking.getSeats();
        for (Seat s : seats) {
            if (grid[s.row()][s.col()] == booking) {
                grid[s.row()][s.col()] = null;
            }
        }
    }

    public void print() {
        StringBuilder output = new StringBuilder();
        for (int r = 0; r < rows; ++r) {
            lockRow(r);
            try {
                for (int c = 0; c < cols; ++c) {
                    Booking booking = grid[r][c];
                    BookingStatus status = booking == null ? null : booking.getStatus();
                    if (status == BookingStatus.PAID) {
                        output.append("X ");
                    } else if (status == BookingStatus.PENDING_PAYMENT) {
                        output.append("? ");
                    } else {
                        output.append("_ ");
                    }
                }
            } finally {
                unlockRow(r);
            }
            output.append(System.lineSeparator());
        }
        System.out.print(output);
    }

    void lockRow(int row) {
        rowLocks[row].lock();
    }

    void unlockRow(int row) {
        rowLocks[row].unlock();
    }
}
