package model.pricing;

import java.util.List;
import model.catalog.Seat;

public class WeekendPricingStrategy implements PricingStrategy {
    private static final double BASE_PRICE = 200.0;
    private static final double WEEKEND_SURCHARGE = 1.2;

    @Override
    public double calculatePrice(List<Seat> seats) {
        return seats.stream().mapToDouble(seat -> BASE_PRICE * seat.getBasePriceMultiplier() * WEEKEND_SURCHARGE).sum();
    }
}
