package model.booking;

import model.catalog.Seat;

public class RegularTicket extends Ticket {
    public RegularTicket(String id, Seat seat, double fare) {
        super(id, seat, fare);
    }

    @Override
    public String getCategory() {
        return "REGULAR";
    }
}
