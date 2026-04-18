package model.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.booking.Booking;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.payment.PaymentStrategy;

public class BookingFacade {
    private final SeatLockManager seatLockManager;
    private final BookingManager bookingManager;

    public BookingFacade(SeatLockManager seatLockManager, BookingManager bookingManager) {
        this.seatLockManager = seatLockManager;
        this.bookingManager = bookingManager;
    }

    public Optional<Booking> createBooking(User user, Show show, List<Seat> seats, PaymentStrategy paymentStrategy, String promoCode) {
        boolean locked = seatLockManager.lockSeats(show, seats, user.getId());
        if (!locked) {
            return Optional.empty();
        }

        Optional<Booking> booking = bookingManager.createBooking(user, show, seats, paymentStrategy, promoCode);
        if (booking.isEmpty()) {
            seatLockManager.unlockSeats(show, seats, user.getId());
        }
        return booking;
    }

    public List<Seat> getAvailableSeats(Show show) {
        return new ArrayList<>(seatLockManager.getAvailableSeats(show));
    }

    public List<Booking> userBookings(String userId) {
        return bookingManager.findByUser(userId);
    }

    public boolean cancelBooking(String bookingId, User user) {
        return bookingManager.cancelBooking(bookingId, user);
    }
}
