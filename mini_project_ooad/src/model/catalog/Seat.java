package model.catalog;

import model.flyweight.SeatTypeData;

public class Seat {
    private final String id;
    private final int row;
    private final int col;
    private SeatStatus status;
    private final SeatTypeData seatTypeData;

    public Seat(String id, int row, int col, SeatTypeData seatTypeData) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.seatTypeData = seatTypeData;
        this.status = SeatStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public SeatType getType() {
        return seatTypeData.getSeatType();
    }

    public double getBasePriceMultiplier() {
        return seatTypeData.getPriceMultiplier();
    }

    @Override
    public String toString() {
        return id + "(" + getType() + "," + status + ")";
    }
}
