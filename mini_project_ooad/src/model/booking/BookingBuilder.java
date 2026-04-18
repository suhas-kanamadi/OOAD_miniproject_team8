package model.booking;

import java.util.ArrayList;
import java.util.List;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.payment.Payment;

public class BookingBuilder {
    private String id;
    private User user;
    private Show show;
    private List<Seat> seats = new ArrayList<>();
    private double totalAmount;
    private Payment payment;
    private List<Ticket> tickets = new ArrayList<>();

    public BookingBuilder id(String id) {
        this.id = id;
        return this;
    }

    public BookingBuilder user(User user) {
        this.user = user;
        return this;
    }

    public BookingBuilder show(Show show) {
        this.show = show;
        return this;
    }

    public BookingBuilder seats(List<Seat> seats) {
        this.seats = new ArrayList<>(seats);
        return this;
    }

    public BookingBuilder totalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    public BookingBuilder payment(Payment payment) {
        this.payment = payment;
        return this;
    }

    public BookingBuilder tickets(List<Ticket> tickets) {
        this.tickets = new ArrayList<>(tickets);
        return this;
    }

    public Booking build() {
        return new Booking(id, user, show, seats, totalAmount, payment, tickets);
    }
}
