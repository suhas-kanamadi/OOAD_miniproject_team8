package model.booking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.payment.Payment;

public class Booking {
    private final String id;
    private final User user;
    private final Show show;
    private final List<Seat> seats;
    private final double totalAmount;
    private final List<Ticket> tickets;
    private Payment payment;
    private BookingState state;

    Booking(String id, User user, Show show, List<Seat> seats, double totalAmount, Payment payment, List<Ticket> tickets) {
        this.id = id;
        this.user = user;
        this.show = show;
        this.seats = new ArrayList<>(seats);
        this.totalAmount = totalAmount;
        this.payment = payment;
        this.tickets = new ArrayList<>(tickets);
        this.state = BookingState.PAYMENT_PENDING;
    }

    public String getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Show getShow() {
        return show;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Payment getPayment() {
        return payment;
    }

    public BookingState getState() {
        return state;
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public void confirmBooking() {
        state = BookingState.BOOKING_CONFIRMED;
    }

    public void issueTicket() {
        state = BookingState.TICKET_ISSUED;
    }

    public void failPayment(Payment payment) {
        this.payment = payment;
        state = BookingState.PAYMENT_FAILED;
    }

    public void releaseSeats() {
        state = BookingState.SEATS_RELEASED;
    }

    public void cancel() {
        state = BookingState.CANCELLED;
    }
}
