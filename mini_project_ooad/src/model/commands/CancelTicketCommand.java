package model.commands;

import model.catalog.User;
import model.service.BookingFacade;

public class CancelTicketCommand implements BookingCommand {
    private final BookingFacade bookingFacade;
    private final String bookingId;
    private final User user;

    public CancelTicketCommand(BookingFacade bookingFacade, String bookingId, User user) {
        this.bookingFacade = bookingFacade;
        this.bookingId = bookingId;
        this.user = user;
    }

    @Override
    public boolean execute() {
        return bookingFacade.cancelBooking(bookingId, user);
    }
}
