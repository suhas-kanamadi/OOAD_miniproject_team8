package model.flyweight;

import java.util.EnumMap;
import java.util.Map;
import model.catalog.SeatType;

public class SeatTypeFlyweightFactory {
    private static final Map<SeatType, SeatTypeData> CACHE = new EnumMap<>(SeatType.class);

    static {
        CACHE.put(SeatType.REGULAR, new SeatTypeData(SeatType.REGULAR, 1.0));
        CACHE.put(SeatType.PREMIUM, new SeatTypeData(SeatType.PREMIUM, 1.35));
        CACHE.put(SeatType.RECLINER, new SeatTypeData(SeatType.RECLINER, 1.6));
        CACHE.put(SeatType.VIP, new SeatTypeData(SeatType.VIP, 2.0));
    }

    private SeatTypeFlyweightFactory() {
    }

    public static SeatTypeData getSeatTypeData(SeatType seatType) {
        return CACHE.get(seatType);
    }
}
