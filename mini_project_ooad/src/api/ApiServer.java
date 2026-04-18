package api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import controller.AdminController;
import controller.AuthController;
import controller.BookingController;
import controller.MovieController;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import model.booking.Booking;
import model.catalog.Movie;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.catalog.UserRole;
import model.pricing.WeekdayPricingStrategy;
import model.pricing.WeekendPricingStrategy;
import model.service.DemoDataSeeder;
import model.service.MovieBookingService;

public class ApiServer {
    private final MovieBookingService service;
    private final AuthController authController;
    private final MovieController movieController;
    private final BookingController bookingController;
    private final AdminController adminController;

    public ApiServer() {
        this.service = MovieBookingService.getInstance();
        DemoDataSeeder.seed(service);
        this.authController = new AuthController(service);
        this.movieController = new MovieController(service);
        this.bookingController = new BookingController(service);
        this.adminController = new AdminController(service);
    }

    public static void main(String[] args) throws IOException {
        new ApiServer().start(8080);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/auth/register", this::handleRegister);
        server.createContext("/api/auth/login", this::handleLogin);
        server.createContext("/api/movies", this::handleMovies);
        server.createContext("/api/shows", this::handleShows);
        server.createContext("/api/seats", this::handleSeats);
        server.createContext("/api/bookings/create", this::handleCreateBooking);
        server.createContext("/api/bookings", this::handleBookings);
        server.createContext("/api/bookings/cancel", this::handleCancelBooking);
        server.createContext("/api/admin/movies/add", this::handleAdminAddMovie);
        server.createContext("/api/admin/movies/remove", this::handleAdminRemoveMovie);
        server.createContext("/api/admin/shows/add", this::handleAdminAddShow);
        server.createContext("/api/admin/shows/remove", this::handleAdminRemoveShow);
        server.createContext("/api/admin/customers", this::handleAdminCustomers);
        server.createContext("/api/admin/customers/block", this::handleAdminBlock);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("API running on http://localhost:" + port);
    }

    private void handleRegister(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        try {
            User user = authController.register(req(body, "name"), req(body, "email"), req(body, "password"));
            writeJson(ex, 200, "{\"id\":\"" + esc(user.getId()) + "\",\"email\":\"" + esc(user.getEmail()) + "\",\"role\":\"" + user.getRole() + "\"}");
        } catch (RuntimeException err) {
            badRequest(ex, err.getMessage());
        }
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        Optional<User> user = authController.login(body.getOrDefault("email", ""), body.getOrDefault("password", ""));
        String role = body.getOrDefault("role", "CUSTOMER");
        if (user.isEmpty() || !user.get().getRole().name().equals(role)) {
            badRequest(ex, "Invalid credentials");
            return;
        }

        User u = user.get();
        writeJson(ex, 200,
                "{\"id\":\"" + esc(u.getId()) + "\",\"name\":\"" + esc(u.getName()) + "\",\"email\":\"" + esc(u.getEmail()) + "\",\"role\":\"" + u.getRole() + "\",\"blocked\":" + u.isBlocked() + "}");
    }

    private void handleMovies(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        List<String> rows = new ArrayList<>();
        for (Movie movie : movieController.browseMovies()) {
            rows.add("{\"id\":\"" + esc(movie.getId()) + "\",\"title\":\"" + esc(movie.getTitle()) + "\",\"durationInMinutes\":" + movie.getDurationInMinutes() + "}");
        }
        writeJson(ex, 200, "[" + String.join(",", rows) + "]");
    }

    private void handleShows(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        List<String> rows = new ArrayList<>();
        for (Show show : movieController.browseShows()) {
            var cinema = service.findCinemaForShow(show);
            rows.add("{\"id\":\"" + esc(show.getId())
                    + "\",\"movieId\":\"" + esc(show.getMovie().getId())
                    + "\",\"movieTitle\":\"" + esc(show.getMovie().getTitle())
                    + "\",\"city\":\"" + esc(cinema == null ? "-" : cinema.getCity().getName())
                    + "\",\"cinema\":\"" + esc(cinema == null ? "-" : cinema.getName())
                    + "\",\"screen\":\"" + esc(show.getScreen().getId())
                    + "\",\"startTime\":\"" + esc(show.getStartTime().toString())
                    + "\",\"pricingType\":\"" + (show.getStartTime().getDayOfWeek().getValue() >= 6 ? "WEEKEND" : "WEEKDAY")
                    + "\"}");
        }
        writeJson(ex, 200, "[" + String.join(",", rows) + "]");
    }

    private void handleSeats(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        String showId = queryParam(ex, "showId");
        Optional<Show> show = movieController.getShow(showId);
        if (show.isEmpty()) {
            badRequest(ex, "Show not found");
            return;
        }

        List<String> rows = new ArrayList<>();
        for (Seat seat : bookingController.availableSeats(show.get())) {
            rows.add("{\"id\":\"" + esc(seat.getId()) + "\",\"row\":" + seat.getRow() + ",\"col\":" + seat.getCol() + ",\"type\":\"" + seat.getType() + "\",\"status\":\"" + seat.getStatus() + "\"}");
        }
        writeJson(ex, 200, "[" + String.join(",", rows) + "]");
    }

    private void handleCreateBooking(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        Map<String, String> body = parseForm(readBody(ex));
        Optional<User> user = service.findUserById(body.getOrDefault("userId", ""));
        Optional<Show> show = movieController.getShow(body.getOrDefault("showId", ""));
        if (user.isEmpty() || show.isEmpty()) {
            badRequest(ex, "Invalid show/user");
            return;
        }

        List<String> ids = splitCsv(body.getOrDefault("seatIds", ""));
        List<Seat> selected = show.get().getScreen().getSeats().stream().filter(s -> ids.contains(s.getId())).collect(Collectors.toList());

        Optional<Booking> booking = bookingController.createBooking(
                user.get(),
                show.get(),
                selected,
                body.getOrDefault("cardNumber", ""),
                body.getOrDefault("cvv", ""),
                body.getOrDefault("promoCode", ""));

        if (booking.isEmpty()) {
            badRequest(ex, "Booking failed");
            return;
        }

        Booking b = booking.get();
        writeJson(ex, 200,
                "{\"id\":\"" + esc(b.getId()) + "\",\"showId\":\"" + esc(b.getShow().getId()) + "\",\"movieTitle\":\"" + esc(b.getShow().getMovie().getTitle()) + "\",\"totalAmount\":" + b.getTotalAmount() + ",\"state\":\"" + b.getState() + "\"}");
    }

    private void handleBookings(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        String userId = queryParam(ex, "userId");
        Optional<User> user = service.findUserById(userId);
        if (user.isEmpty()) {
            badRequest(ex, "Invalid user");
            return;
        }

        List<String> rows = new ArrayList<>();
        for (Booking b : bookingController.userBookings(user.get())) {
            String seats = b.getSeats().stream().map(s -> "\"" + esc(s.getId()) + "\"").collect(Collectors.joining(","));
            rows.add("{\"id\":\"" + esc(b.getId()) + "\",\"showId\":\"" + esc(b.getShow().getId()) + "\",\"movieTitle\":\"" + esc(b.getShow().getMovie().getTitle()) + "\",\"seats\":[" + seats + "],\"totalAmount\":" + b.getTotalAmount() + ",\"state\":\"" + b.getState() + "\"}");
        }
        writeJson(ex, 200, "[" + String.join(",", rows) + "]");
    }

    private void handleCancelBooking(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        Map<String, String> body = parseForm(readBody(ex));
        Optional<User> user = service.findUserById(body.getOrDefault("userId", ""));
        if (user.isEmpty()) {
            badRequest(ex, "Invalid user");
            return;
        }

        boolean ok = bookingController.cancelBooking(user.get(), body.getOrDefault("bookingId", ""));
        if (!ok) {
            badRequest(ex, "Unable to cancel");
            return;
        }
        writeJson(ex, 200, "{\"ok\":true}");
    }

    private void handleAdminAddMovie(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        adminController.addMovie(req(body, "id"), req(body, "title"), Integer.parseInt(body.getOrDefault("durationInMinutes", "120")));
        writeJson(ex, 200, "{\"ok\":true}");
    }

    private void handleAdminRemoveMovie(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        boolean ok = adminController.removeMovie(body.getOrDefault("movieId", ""));
        writeJson(ex, 200, "{\"ok\":" + ok + "}");
    }

    private void handleAdminAddShow(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));

        LocalDateTime startTime = parseDateTime(body.getOrDefault("startTime", ""));
        String pricing = body.getOrDefault("pricingType", "WEEKDAY");
        if ("WEEKEND".equalsIgnoreCase(pricing)) {
            adminController.addShow(req(body, "id"), req(body, "movieId"), req(body, "screen"), startTime, new WeekendPricingStrategy());
        } else {
            adminController.addShow(req(body, "id"), req(body, "movieId"), req(body, "screen"), startTime, new WeekdayPricingStrategy());
        }
        writeJson(ex, 200, "{\"ok\":true}");
    }

    private void handleAdminRemoveShow(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        boolean ok = adminController.removeShow(body.getOrDefault("showId", ""));
        writeJson(ex, 200, "{\"ok\":" + ok + "}");
    }

    private void handleAdminCustomers(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        List<String> rows = new ArrayList<>();
        for (User user : adminController.customers()) {
            rows.add("{\"id\":\"" + esc(user.getId()) + "\",\"name\":\"" + esc(user.getName()) + "\",\"email\":\"" + esc(user.getEmail()) + "\",\"blocked\":" + user.isBlocked() + "}");
        }
        writeJson(ex, 200, "[" + String.join(",", rows) + "]");
    }

    private void handleAdminBlock(HttpExchange ex) throws IOException {
        if (preflight(ex)) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }
        Map<String, String> body = parseForm(readBody(ex));
        boolean blocked = Boolean.parseBoolean(body.getOrDefault("blocked", "false"));
        String email = body.getOrDefault("email", "");
        if (blocked) {
            adminController.blockCustomer(email);
        } else {
            adminController.unblockCustomer(email);
        }
        writeJson(ex, 200, "{\"ok\":true}");
    }

    private boolean preflight(HttpExchange ex) throws IOException {
        addCors(ex);
        if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
            ex.sendResponseHeaders(204, -1);
            ex.close();
            return true;
        }
        return false;
    }

    private void methodNotAllowed(HttpExchange ex) throws IOException {
        writeJson(ex, 405, "{\"error\":\"Method not allowed\"}");
    }

    private void badRequest(HttpExchange ex, String message) throws IOException {
        writeJson(ex, 400, "{\"error\":\"" + esc(message) + "\"}");
    }

    private void writeJson(HttpExchange ex, int status, String json) throws IOException {
        addCors(ex);
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(data);
        }
    }

    private void addCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private String readBody(HttpExchange ex) throws IOException {
        InputStream in = ex.getRequestBody();
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private Map<String, String> parseForm(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        String[] pairs = raw.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            String key = decode(kv[0]);
            String val = kv.length > 1 ? decode(kv[1]) : "";
            map.put(key, val);
        }
        return map;
    }

    private String queryParam(HttpExchange ex, String name) {
        String query = ex.getRequestURI().getRawQuery();
        if (query == null || query.isBlank()) {
            return "";
        }
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length > 0 && name.equals(decode(kv[0]))) {
                return kv.length > 1 ? decode(kv[1]) : "";
            }
        }
        return "";
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String s : csv.split(",")) {
            String v = s.trim();
            if (!v.isEmpty()) {
                out.add(v);
            }
        }
        return out;
    }

    private LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) {
            return LocalDateTime.now().plusHours(1);
        }
        try {
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException ex) {
            return LocalDateTime.now().plusHours(1);
        }
    }

    private String req(Map<String, String> map, String key) {
        String value = map.getOrDefault(key, "");
        if (value.isBlank()) {
            throw new IllegalArgumentException("Missing " + key);
        }
        return value;
    }

    private String esc(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
