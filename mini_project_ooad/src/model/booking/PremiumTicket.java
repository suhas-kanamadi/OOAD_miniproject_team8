package model.booking;

import model.catalog.Seat;

public class PremiumTicket extends Ticket {
    public PremiumTicket(String id, Seat seat, double fare) {
        super(id, seat, fare);
    }

    @Override
    public String getCategory() {
        return "PREMIUM";
    }
}
