package controller;

import java.time.LocalDateTime;
import java.util.List;
import model.catalog.Movie;
import model.catalog.Screen;
import model.catalog.User;
import model.pricing.PricingStrategy;
import model.service.MovieBookingService;

public class AdminController {
    private final MovieBookingService service;

    public AdminController(MovieBookingService service) {
        this.service = service;
    }

    public void addMovie(String id, String title, int durationMins) {
        service.addMovie(new Movie(id, title, durationMins));
    }

    public boolean removeMovie(String movieId) {
        return service.removeMovie(movieId);
    }

    public void addShow(String showId, String movieId, String screenId, LocalDateTime startTime, PricingStrategy strategy) {
        service.addShow(showId, movieId, screenId, startTime, strategy);
    }

    public boolean removeShow(String showId) {
        return service.removeShow(showId);
    }

    public void blockCustomer(String email) {
        service.blockCustomer(email);
    }

    public void unblockCustomer(String email) {
        service.unblockCustomer(email);
    }

    public List<User> customers() {
        return service.getAllCustomers();
    }

    public Screen findAnyScreen() {
        return service.getAllShows().isEmpty() ? null : service.getAllShows().get(0).getScreen();
    }
}
