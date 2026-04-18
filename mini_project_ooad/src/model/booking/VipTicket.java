package model.booking;

import model.catalog.Seat;

public class VipTicket extends Ticket {
    public VipTicket(String id, Seat seat, double fare) {
        super(id, seat, fare);
    }

    @Override
    public String getCategory() {
        return "VIP";
    }
}
