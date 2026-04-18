package controller;

import java.util.Optional;
import model.catalog.User;
import model.service.MovieBookingService;

public class AuthController {
    private final MovieBookingService service;

    public AuthController(MovieBookingService service) {
        this.service = service;
    }

    public User register(String name, String email, String password) {
        return service.createUser(name, email, password);
    }

    public Optional<User> login(String email, String password) {
        return service.login(email, password);
    }
}
