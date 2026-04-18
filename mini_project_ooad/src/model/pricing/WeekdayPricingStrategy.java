package model.pricing;

import java.util.List;
import model.catalog.Seat;

public class WeekdayPricingStrategy implements PricingStrategy {
    private static final double BASE_PRICE = 200.0;

    @Override
    public double calculatePrice(List<Seat> seats) {
        return seats.stream().mapToDouble(seat -> BASE_PRICE * seat.getBasePriceMultiplier()).sum();
    }
}
