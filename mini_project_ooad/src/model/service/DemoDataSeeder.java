package model.service;

import controller.AdminController;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.catalog.Screen;
import model.catalog.Seat;
import model.catalog.SeatType;
import model.flyweight.SeatTypeFlyweightFactory;
import model.pricing.WeekdayPricingStrategy;
import model.pricing.WeekendPricingStrategy;
import model.prototype.SeatLayoutTemplate;

public final class DemoDataSeeder {
    private DemoDataSeeder() {
    }

    public static void seed(MovieBookingService service) {
        if (!service.getAllMovies().isEmpty()) {
            return;
        }

        AdminController adminController = new AdminController(service);
        service.createAdmin("System Admin", "admin@movie.com", "admin123");
        service.addCity("CITY-1", "Bangalore");

        Screen screen1 = createScreen("SCR-1", "S");
        Screen screen2 = createScreen("SCR-2", "S2");
        service.addCinema("CIN-1", "PVR Orion", "CITY-1", List.of(screen1, screen2));

        adminController.addMovie("MOV-1", "Inception", 148);
        adminController.addMovie("MOV-2", "Interstellar", 169);
        adminController.addShow("SHOW-1", "MOV-1", "SCR-1", LocalDateTime.now().plusHours(2), new WeekdayPricingStrategy());
        adminController.addShow("SHOW-2", "MOV-2", "SCR-2", LocalDateTime.now().plusHours(5), new WeekendPricingStrategy());
    }

    private static Screen createScreen(String screenId, String seatPrefix) {
        List<Seat> templateSeats = new ArrayList<>();
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 5; col++) {
                SeatType type = row == 1 ? SeatType.VIP : (row == 2 ? SeatType.PREMIUM : SeatType.REGULAR);
                templateSeats.add(new Seat(seatPrefix + "-" + row + "-" + col, row, col,
                        SeatTypeFlyweightFactory.getSeatTypeData(type)));
            }
        }

        SeatLayoutTemplate template = new SeatLayoutTemplate(templateSeats);
        Screen screen = new Screen(screenId);
        for (Seat seat : template.clone().getSeats()) {
            screen.addSeat(seat);
        }
        return screen;
    }
}
