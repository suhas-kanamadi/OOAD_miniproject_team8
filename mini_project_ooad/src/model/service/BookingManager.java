package model.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import model.booking.Booking;
import model.booking.BookingBuilder;
import model.booking.BookingState;
import model.booking.Ticket;
import model.booking.TicketFactory;
import model.catalog.PaymentStatus;
import model.catalog.Seat;
import model.catalog.SeatStatus;
import model.catalog.Show;
import model.catalog.User;
import model.interpreter.PromoCodeInterpreter;
import model.payment.Payment;
import model.payment.PaymentStrategy;

public class BookingManager {
    private final SeatLockManager seatLockManager;
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();

    public BookingManager(SeatLockManager seatLockManager) {
        this.seatLockManager = seatLockManager;
    }

    public Optional<Booking> createBooking(User user, Show show, List<Seat> selectedSeats, PaymentStrategy paymentStrategy, String promoCode) {
        double amount = show.calculatePrice(selectedSeats);
        amount = PromoCodeInterpreter.apply(promoCode, amount);

        Payment payment = paymentStrategy.pay(amount);
        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            return Optional.empty();
        }

        seatLockManager.markSeatsAsBooked(show, selectedSeats, user.getId());
        List<Ticket> tickets = buildTickets(selectedSeats, amount);

        Booking booking = new BookingBuilder()
                .id("BK-" + System.nanoTime())
                .user(user)
                .show(show)
                .seats(selectedSeats)
                .totalAmount(amount)
                .payment(payment)
                .tickets(tickets)
                .build();

        booking.confirmBooking();
        booking.issueTicket();
        bookings.put(booking.getId(), booking);
        return Optional.of(booking);
    }

    public Optional<Booking> findById(String bookingId) {
        return Optional.ofNullable(bookings.get(bookingId));
    }

    public List<Booking> findByUser(String userId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getUser().getId().equals(userId)) {
                result.add(booking);
            }
        }
        return result;
    }

    public boolean cancelBooking(String bookingId, User user) {
        Booking booking = bookings.get(bookingId);
        if (booking == null || !booking.getUser().getId().equals(user.getId())) {
            return false;
        }
        if (booking.getState() == BookingState.CANCELLED) {
            return false;
        }

        for (Seat seat : booking.getSeats()) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                seat.setStatus(SeatStatus.AVAILABLE);
            }
        }

        booking.cancel();
        return true;
    }

    private List<Ticket> buildTickets(List<Seat> seats, double amount) {
        List<Ticket> tickets = new ArrayList<>();
        if (seats.isEmpty()) {
            return tickets;
        }

        double perSeat = amount / seats.size();
        for (Seat seat : seats) {
            tickets.add(TicketFactory.createTicket(seat, perSeat));
        }
        return tickets;
    }
}
