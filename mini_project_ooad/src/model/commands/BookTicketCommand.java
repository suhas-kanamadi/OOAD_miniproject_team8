package model.commands;

import java.util.List;
import java.util.Optional;
import model.booking.Booking;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.payment.PaymentStrategy;
import model.service.BookingFacade;

public class BookTicketCommand implements BookingCommand {
    private final BookingFacade bookingFacade;
    private final User user;
    private final Show show;
    private final List<Seat> seats;
    private final PaymentStrategy paymentStrategy;
    private final String promoCode;
    private Optional<Booking> booking = Optional.empty();

    public BookTicketCommand(BookingFacade bookingFacade, User user, Show show, List<Seat> seats, PaymentStrategy paymentStrategy, String promoCode) {
        this.bookingFacade = bookingFacade;
        this.user = user;
        this.show = show;
        this.seats = seats;
        this.paymentStrategy = paymentStrategy;
        this.promoCode = promoCode;
    }

    @Override
    public boolean execute() {
        booking = bookingFacade.createBooking(user, show, seats, paymentStrategy, promoCode);
        return booking.isPresent();
    }

    public Optional<Booking> getBooking() {
        return booking;
    }
}
