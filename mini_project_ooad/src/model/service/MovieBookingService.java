package model.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import model.catalog.Cinema;
import model.catalog.City;
import model.catalog.Movie;
import model.catalog.Screen;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.catalog.UserRole;
import model.observer.UserObserver;
import model.payment.PaymentGateway;
import model.payment.PaymentGatewayAdapter;
import model.payment.PaymentProxy;
import model.payment.ThirdPartyPaymentProvider;
import model.pricing.PricingStrategy;

public class MovieBookingService {
    private static MovieBookingService instance;

    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Movie> movies = new HashMap<>();
    private final Map<String, Cinema> cinemas = new HashMap<>();
    private final Map<String, City> cities = new HashMap<>();
    private final Map<String, Show> shows = new HashMap<>();
    private final Set<String> blockedUsers = new HashSet<>();

    private final SeatLockManager seatLockManager;
    private final BookingManager bookingManager;
    private final BookingFacade bookingFacade;
    private final PaymentGateway paymentGateway;

    private MovieBookingService() {
        seatLockManager = new SeatLockManager();
        bookingManager = new BookingManager(seatLockManager);
        bookingFacade = new BookingFacade(seatLockManager, bookingManager);
        paymentGateway = new PaymentProxy(new PaymentGatewayAdapter(new ThirdPartyPaymentProvider()), blockedUsers);
    }

    public static synchronized MovieBookingService getInstance() {
        if (instance == null) {
            instance = new MovieBookingService();
        }
        return instance;
    }

    public User createUser(String name, String email, String password) {
        String id = "USR-" + (users.size() + 1);
        User user = new User(id, name, email, password, UserRole.CUSTOMER);
        users.put(email.toLowerCase(), user);

        for (Movie movie : movies.values()) {
            movie.addObserver(new UserObserver(user));
        }
        return user;
    }

    public User createAdmin(String name, String email, String password) {
        String id = "ADM-" + (users.size() + 1);
        User user = new User(id, name, email, password, UserRole.ADMIN);
        users.put(email.toLowerCase(), user);
        return user;
    }

    public Optional<User> login(String email, String password) {
        User user = users.get(email.toLowerCase());
        if (user == null || !user.passwordMatches(password)) {
            return Optional.empty();
        }
        if (user.getRole() == UserRole.CUSTOMER && user.isBlocked()) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    public Optional<User> findUserById(String userId) {
        for (User user : users.values()) {
            if (user.getId().equals(userId)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }

    public Optional<User> findUserByEmail(String email) {
        return Optional.ofNullable(users.get(email.toLowerCase()));
    }

    public City addCity(String id, String name) {
        City city = new City(id, name);
        cities.put(id, city);
        return city;
    }

    public Cinema addCinema(String id, String name, String cityId, List<Screen> screens) {
        City city = cities.get(cityId);
        Cinema cinema = new Cinema(id, name, city, screens);
        cinemas.put(id, cinema);
        return cinema;
    }

    public void addMovie(Movie movie) {
        movies.put(movie.getId(), movie);
        for (User user : users.values()) {
            if (user.getRole() == UserRole.CUSTOMER) {
                movie.addObserver(new UserObserver(user));
            }
        }
    }

    public boolean removeMovie(String movieId) {
        return movies.remove(movieId) != null;
    }

    public Show addShow(String showId, String movieId, String screenId, LocalDateTime startTime, PricingStrategy pricingStrategy) {
        Movie movie = movies.get(movieId);
        Screen screen = findScreenById(screenId);
        Show show = new Show(showId, movie, screen, startTime, pricingStrategy);
        shows.put(showId, show);
        return show;
    }

    public boolean removeShow(String showId) {
        return shows.remove(showId) != null;
    }

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies.values());
    }

    public List<Show> getAllShows() {
        return new ArrayList<>(shows.values());
    }

    public List<Cinema> getAllCinemas() {
        return new ArrayList<>(cinemas.values());
    }

    public List<Show> findShows(String movieName, String cityName) {
        List<Show> result = new ArrayList<>();
        for (Show show : shows.values()) {
            Cinema cinema = findCinemaForShow(show);
            if (cinema == null) {
                continue;
            }
            boolean movieMatch = show.getMovie().getTitle().equalsIgnoreCase(movieName);
            boolean cityMatch = cinema.getCity().getName().equalsIgnoreCase(cityName);
            if (movieMatch && cityMatch) {
                result.add(show);
            }
        }
        return result;
    }

    public Cinema findCinemaForShow(Show show) {
        for (Cinema cinema : cinemas.values()) {
            for (Screen screen : cinema.getScreens()) {
                if (screen.getId().equals(show.getScreen().getId())) {
                    return cinema;
                }
            }
        }
        return null;
    }

    public Optional<Show> findShowById(String showId) {
        return Optional.ofNullable(shows.get(showId));
    }

    public BookingFacade getBookingFacade() {
        return bookingFacade;
    }

    public PaymentGateway getPaymentGateway() {
        return paymentGateway;
    }

    public void blockCustomer(String email) {
        User user = users.get(email.toLowerCase());
        if (user != null && user.getRole() == UserRole.CUSTOMER) {
            user.setBlocked(true);
            blockedUsers.add(user.getId());
        }
    }

    public void unblockCustomer(String email) {
        User user = users.get(email.toLowerCase());
        if (user != null && user.getRole() == UserRole.CUSTOMER) {
            user.setBlocked(false);
            blockedUsers.remove(user.getId());
        }
    }

    public List<User> getAllCustomers() {
        List<User> customers = new ArrayList<>();
        for (User user : users.values()) {
            if (user.getRole() == UserRole.CUSTOMER) {
                customers.add(user);
            }
        }
        return customers;
    }

    private Screen findScreenById(String screenId) {
        for (Cinema cinema : cinemas.values()) {
            for (Screen screen : cinema.getScreens()) {
                if (screen.getId().equals(screenId)) {
                    return screen;
                }
            }
        }
        throw new IllegalArgumentException("Screen not found: " + screenId);
    }

    public void shutdown() {
        seatLockManager.shutdown();
    }

    public List<Seat> getSeatLayout(String showId) {
        Show show = shows.get(showId);
        if (show == null) {
            return List.of();
        }
        return show.getScreen().getSeats();
    }
}
