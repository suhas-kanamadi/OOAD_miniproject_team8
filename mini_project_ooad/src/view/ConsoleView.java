package view;

import controller.AdminController;
import controller.AuthController;
import controller.BookingController;
import controller.MovieController;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;
import model.booking.Booking;
import model.catalog.Cinema;
import model.catalog.Movie;
import model.catalog.Screen;
import model.catalog.Seat;
import model.catalog.SeatType;
import model.catalog.Show;
import model.catalog.User;
import model.catalog.UserRole;
import model.flyweight.SeatTypeFlyweightFactory;
import model.pricing.PricingStrategy;
import model.pricing.WeekdayPricingStrategy;
import model.pricing.WeekendPricingStrategy;
import model.prototype.SeatLayoutTemplate;
import model.service.MovieBookingService;

public class ConsoleView {
    private final Scanner scanner = new Scanner(System.in);

    private final MovieBookingService service = MovieBookingService.getInstance();
    private final AuthController authController = new AuthController(service);
    private final MovieController movieController = new MovieController(service);
    private final BookingController bookingController = new BookingController(service);
    private final AdminController adminController = new AdminController(service);

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public void start() {
        seedData();

        boolean running = true;
        while (running) {
            System.out.println("\n=== Movie Ticket Booking System ===");
            System.out.println("1. Register Customer");
            System.out.println("2. Login Customer");
            System.out.println("3. Login Admin");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    registerCustomer();
                    break;
                case "2":
                    login(UserRole.CUSTOMER).ifPresent(this::customerMenu);
                    break;
                case "3":
                    login(UserRole.ADMIN).ifPresent(this::adminMenu);
                    break;
                case "0":
                    running = false;
                    service.shutdown();
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void registerCustomer() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authController.register(name, email, password);
        System.out.println("Registered customer with ID: " + user.getId());
    }

    private Optional<User> login(UserRole expectedRole) {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        Optional<User> user = authController.login(email, password);
        if (user.isEmpty() || user.get().getRole() != expectedRole) {
            System.out.println("Login failed.");
            return Optional.empty();
        }
        return user;
    }

    private void customerMenu(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n=== Customer Panel ===");
            System.out.println("1. Browse Movies");
            System.out.println("2. Browse Showtimes");
            System.out.println("3. Search Shows (Movie + City)");
            System.out.println("4. Book Ticket");
            System.out.println("5. View Bookings");
            System.out.println("6. Cancel Booking");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            switch (scanner.nextLine()) {
                case "1":
                    browseMovies();
                    break;
                case "2":
                    browseShows();
                    break;
                case "3":
                    searchShows();
                    break;
                case "4":
                    createBooking(user);
                    break;
                case "5":
                    viewBookings(user);
                    break;
                case "6":
                    cancelBooking(user);
                    break;
                case "0":
                    active = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void adminMenu(User admin) {
        boolean active = true;
        while (active) {
            System.out.println("\n=== Admin Panel ===");
            System.out.println("1. Add Movie");
            System.out.println("2. Remove Movie");
            System.out.println("3. Add Show");
            System.out.println("4. Remove Show");
            System.out.println("5. Block Customer");
            System.out.println("6. Unblock Customer");
            System.out.println("7. List Customers");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            switch (scanner.nextLine()) {
                case "1":
                    addMovie();
                    break;
                case "2":
                    removeMovie();
                    break;
                case "3":
                    addShow();
                    break;
                case "4":
                    removeShow();
                    break;
                case "5":
                    blockCustomer();
                    break;
                case "6":
                    unblockCustomer();
                    break;
                case "7":
                    listCustomers();
                    break;
                case "0":
                    active = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void browseMovies() {
        List<Movie> movies = movieController.browseMovies();
        if (movies.isEmpty()) {
            System.out.println("No movies available.");
            return;
        }

        for (Movie movie : movies) {
            System.out.println(movie.getId() + " | " + movie.getTitle() + " | " + movie.getDurationInMinutes() + " mins");
        }
    }

    private void browseShows() {
        List<Show> shows = movieController.browseShows();
        if (shows.isEmpty()) {
            System.out.println("No shows available.");
            return;
        }

        for (Show show : shows) {
            Cinema cinema = service.findCinemaForShow(show);
            System.out.println(show.getId() + " | " + show.getMovie().getTitle() + " | " + cinema.getName() + " | " + show.getStartTime());
        }
    }

    private void searchShows() {
        System.out.print("Movie title: ");
        String movie = scanner.nextLine();
        System.out.print("City name: ");
        String city = scanner.nextLine();

        List<Show> shows = movieController.searchShows(movie, city);
        if (shows.isEmpty()) {
            System.out.println("No matching shows.");
            return;
        }

        for (Show show : shows) {
            Cinema cinema = service.findCinemaForShow(show);
            System.out.println(show.getId() + " | " + cinema.getName() + " | " + show.getStartTime());
        }
    }

    private void createBooking(User user) {
        browseShows();
        System.out.print("Show ID: ");
        String showId = scanner.nextLine();

        Optional<Show> showOpt = movieController.getShow(showId);
        if (showOpt.isEmpty()) {
            System.out.println("Invalid show.");
            return;
        }

        Show show = showOpt.get();
        List<Seat> available = bookingController.availableSeats(show);
        if (available.isEmpty()) {
            System.out.println("No seats available.");
            return;
        }

        System.out.println("Available seats: " + available.stream().map(Seat::getId).collect(Collectors.joining(", ")));
        System.out.print("Seat IDs (comma separated): ");
        String seatInput = scanner.nextLine();

        List<String> requestedIds = Arrays.stream(seatInput.split(",")).map(String::trim).filter(s -> !s.isBlank()).collect(Collectors.toList());
        List<Seat> selected = available.stream().filter(s -> requestedIds.contains(s.getId())).collect(Collectors.toList());
        if (selected.isEmpty()) {
            System.out.println("No valid seats selected.");
            return;
        }

        System.out.print("Promo code (optional, e.g. DISC10/FLAT50): ");
        String promoCode = scanner.nextLine();
        System.out.print("Card number: ");
        String card = scanner.nextLine();
        System.out.print("CVV: ");
        String cvv = scanner.nextLine();

        Optional<Booking> booking = bookingController.createBooking(user, show, selected, card, cvv, promoCode);
        if (booking.isEmpty()) {
            System.out.println("Payment failed or seats unavailable.");
            return;
        }

        Booking b = booking.get();
        System.out.println("Booking Confirmed!");
        System.out.println("Booking ID: " + b.getId());
        System.out.println("Amount: " + b.getTotalAmount());
        System.out.println("Tickets: " + b.getTickets().size());
    }

    private void viewBookings(User user) {
        List<Booking> bookings = bookingController.userBookings(user);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking booking : bookings) {
            System.out.println(booking.getId() + " | " + booking.getShow().getMovie().getTitle() + " | Seats: " +
                    booking.getSeats().stream().map(Seat::getId).collect(Collectors.joining(",")) +
                    " | State: " + booking.getState());
        }
    }

    private void cancelBooking(User user) {
        System.out.print("Booking ID: ");
        String bookingId = scanner.nextLine();
        boolean cancelled = bookingController.cancelBooking(user, bookingId);
        System.out.println(cancelled ? "Booking cancelled and refund initiated (simulated)." : "Unable to cancel booking.");
    }

    private void addMovie() {
        System.out.print("Movie ID: ");
        String id = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Duration (minutes): ");
        int duration = parseIntOrDefault(scanner.nextLine(), 120);
        adminController.addMovie(id, title, duration);
        System.out.println("Movie added.");
    }

    private void removeMovie() {
        System.out.print("Movie ID to remove: ");
        String movieId = scanner.nextLine();
        boolean removed = adminController.removeMovie(movieId);
        System.out.println(removed ? "Movie removed." : "Movie not found.");
    }

    private void addShow() {
        System.out.print("Show ID: ");
        String showId = scanner.nextLine();
        System.out.print("Movie ID: ");
        String movieId = scanner.nextLine();
        System.out.print("Screen ID: ");
        String screenId = scanner.nextLine();
        System.out.print("Start time (yyyy-MM-ddTHH:mm): ");
        String dateTimeText = scanner.nextLine();
        LocalDateTime start = parseDateTimeOrDefault(dateTimeText, LocalDateTime.now().plusHours(3));
        System.out.print("Pricing type (1=Weekday, 2=Weekend): ");
        String pricingChoice = scanner.nextLine();

        PricingStrategy strategy = "2".equals(pricingChoice) ? new WeekendPricingStrategy() : new WeekdayPricingStrategy();
        adminController.addShow(showId, movieId, screenId, start, strategy);
        System.out.println("Show added.");
    }

    private void removeShow() {
        System.out.print("Show ID to remove: ");
        String showId = scanner.nextLine();
        boolean removed = adminController.removeShow(showId);
        System.out.println(removed ? "Show removed." : "Show not found.");
    }

    private void blockCustomer() {
        System.out.print("Customer email to block: ");
        adminController.blockCustomer(scanner.nextLine());
        System.out.println("Block action completed.");
    }

    private void unblockCustomer() {
        System.out.print("Customer email to unblock: ");
        adminController.unblockCustomer(scanner.nextLine());
        System.out.println("Unblock action completed.");
    }

    private void listCustomers() {
        List<User> customers = adminController.customers();
        if (customers.isEmpty()) {
            System.out.println("No customers available.");
            return;
        }

        for (User customer : customers) {
            System.out.println(customer.getId() + " | " + customer.getEmail() + " | blocked=" + customer.isBlocked());
        }
    }

    private int parseIntOrDefault(String input, int defaultValue) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private LocalDateTime parseDateTimeOrDefault(String input, LocalDateTime defaultValue) {
        try {
            return LocalDateTime.parse(input, formatter);
        } catch (Exception ex) {
            return defaultValue;
        }
    }

    private void seedData() {
        service.createAdmin("System Admin", "admin@movie.com", "admin123");
        service.addCity("CITY-1", "Bangalore");

        List<Seat> templateSeats = new ArrayList<>();
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 5; col++) {
                SeatType type = row == 1 ? SeatType.VIP : (row == 2 ? SeatType.PREMIUM : SeatType.REGULAR);
                templateSeats.add(new Seat("S-" + row + "-" + col, row, col, SeatTypeFlyweightFactory.getSeatTypeData(type)));
            }
        }

        SeatLayoutTemplate template = new SeatLayoutTemplate(templateSeats);

        Screen screen1 = new Screen("SCR-1");
        for (Seat seat : template.clone().getSeats()) {
            screen1.addSeat(seat);
        }

        Screen screen2 = new Screen("SCR-2");
        for (Seat seat : template.clone().getSeats()) {
            screen2.addSeat(new Seat("S2-" + seat.getRow() + "-" + seat.getCol(), seat.getRow(), seat.getCol(),
                    SeatTypeFlyweightFactory.getSeatTypeData(seat.getType())));
        }

        service.addCinema("CIN-1", "PVR Orion", "CITY-1", List.of(screen1, screen2));

        adminController.addMovie("MOV-1", "Inception", 148);
        adminController.addMovie("MOV-2", "Interstellar", 169);
        adminController.addShow("SHOW-1", "MOV-1", "SCR-1", LocalDateTime.now().plusHours(2), new WeekdayPricingStrategy());
        adminController.addShow("SHOW-2", "MOV-2", "SCR-2", LocalDateTime.now().plusHours(5), new WeekendPricingStrategy());
    }
}
