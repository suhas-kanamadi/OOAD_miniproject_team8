package model.pricing;

import java.util.List;
import model.catalog.Seat;

public interface PricingStrategy {
    double calculatePrice(List<Seat> seats);
}
