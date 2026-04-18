package model.booking;

import model.catalog.Seat;

public abstract class Ticket {
    private final String id;
    private final Seat seat;
    private final double fare;

    protected Ticket(String id, Seat seat, double fare) {
        this.id = id;
        this.seat = seat;
        this.fare = fare;
    }

    public String getId() {
        return id;
    }

    public Seat getSeat() {
        return seat;
    }

    public double getFare() {
        return fare;
    }

    public abstract String getCategory();
}
