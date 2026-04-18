package model.booking;

import model.catalog.Seat;
import model.catalog.SeatType;

public final class TicketFactory {
    private TicketFactory() {
    }

    public static Ticket createTicket(Seat seat, double fare) {
        String id = "TKT-" + System.nanoTime();
        if (seat.getType() == SeatType.VIP || seat.getType() == SeatType.RECLINER) {
            return new VipTicket(id, seat, fare);
        }
        if (seat.getType() == SeatType.PREMIUM) {
            return new PremiumTicket(id, seat, fare);
        }
        return new RegularTicket(id, seat, fare);
    }
}
