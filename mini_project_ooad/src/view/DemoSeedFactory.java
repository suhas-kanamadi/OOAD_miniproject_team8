package view;

import java.util.ArrayList;
import java.util.List;
import model.catalog.Screen;
import model.catalog.Seat;
import model.catalog.SeatType;
import model.flyweight.SeatTypeFlyweightFactory;
import model.prototype.SeatLayoutTemplate;

final class DemoSeedFactory {
    private DemoSeedFactory() {
    }

    static Screen createScreen(String screenId, String seatPrefix) {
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
