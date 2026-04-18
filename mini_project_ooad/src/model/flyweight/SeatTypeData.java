package model.flyweight;

import model.catalog.SeatType;

public class SeatTypeData {
    private final SeatType seatType;
    private final double priceMultiplier;

    public SeatTypeData(SeatType seatType, double priceMultiplier) {
        this.seatType = seatType;
        this.priceMultiplier = priceMultiplier;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}
