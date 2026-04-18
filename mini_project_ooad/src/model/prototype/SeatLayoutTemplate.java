package model.prototype;

import java.util.ArrayList;
import java.util.List;
import model.catalog.Seat;

public class SeatLayoutTemplate implements Cloneable {
    private final List<Seat> seats;

    public SeatLayoutTemplate(List<Seat> seats) {
        this.seats = new ArrayList<>(seats);
    }

    public List<Seat> getSeats() {
        return seats;
    }

    @Override
    public SeatLayoutTemplate clone() {
        return new SeatLayoutTemplate(new ArrayList<>(seats));
    }
}
