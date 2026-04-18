package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.booking.Booking;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.commands.BookTicketCommand;
import model.commands.CancelTicketCommand;
import model.iterator.SeatIterator;
import model.iterator.SimpleIterator;
import model.payment.CreditCardPaymentStrategy;
import model.payment.PaymentStrategy;
import model.payment.PositiveAmountValidationHandler;
import model.payment.UserReferenceValidationHandler;
import model.service.BookingFacade;
import model.service.MovieBookingService;

public class BookingController {
    private final MovieBookingService service;
    private final BookingFacade bookingFacade;

    public BookingController(MovieBookingService service) {
        this.service = service;
        this.bookingFacade = service.getBookingFacade();
    }

    public List<Seat> availableSeats(Show show) {
        List<Seat> seats = bookingFacade.getAvailableSeats(show);
        List<Seat> listed = new ArrayList<>();
        SimpleIterator<Seat> iterator = new SeatIterator(seats);
        while (iterator.hasNext()) {
            listed.add(iterator.next());
        }
        return listed;
    }

    public Optional<Booking> createBooking(User user, Show show, List<Seat> seats, String cardNumber, String cvv, String promoCode) {
        PaymentStrategy paymentStrategy = buildPaymentStrategy(cardNumber, cvv);
        BookTicketCommand command = new BookTicketCommand(bookingFacade, user, show, seats, paymentStrategy, promoCode);
        boolean success = command.execute();
        return success ? command.getBooking() : Optional.empty();
    }

    public boolean cancelBooking(User user, String bookingId) {
        CancelTicketCommand command = new CancelTicketCommand(bookingFacade, bookingId, user);
        return command.execute();
    }

    public List<Booking> userBookings(User user) {
        return bookingFacade.userBookings(user.getId());
    }

    private PaymentStrategy buildPaymentStrategy(String cardNumber, String cvv) {
        PositiveAmountValidationHandler h1 = new PositiveAmountValidationHandler();
        UserReferenceValidationHandler h2 = new UserReferenceValidationHandler();
        h1.setNext(h2);

        return new CreditCardPaymentStrategy(cardNumber, cvv, service.getPaymentGateway(), h1);
    }
}
