package model.iterator;

import java.util.List;
import model.catalog.Seat;

public class SeatIterator implements SimpleIterator<Seat> {
    private final List<Seat> seats;
    private int index;

    public SeatIterator(List<Seat> seats) {
        this.seats = seats;
    }

    @Override
    public boolean hasNext() {
        return index < seats.size();
    }

    @Override
    public Seat next() {
        return seats.get(index++);
    }
}
