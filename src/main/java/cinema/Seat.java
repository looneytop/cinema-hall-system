package cinema;

public record Seat(int row, int col) implements Comparable<Seat> {
    public Seat {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Invalid row or col parameter");
        }
    }

    @Override
    public int compareTo(Seat other) {
        int rowCom = Integer.compare(this.row, other.row);
        return rowCom != 0 ? rowCom : Integer.compare(this.col, other.col);
    }

}