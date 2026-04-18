package model.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import model.catalog.Seat;
import model.catalog.SeatStatus;
import model.catalog.Show;

public class SeatLockManager {
    private static final long LOCK_TIMEOUT_MS = 120000;
    private final Map<String, Map<String, String>> lockedSeats = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public synchronized boolean lockSeats(Show show, List<Seat> seats, String userId) {
        Map<String, String> seatLocks = lockedSeats.computeIfAbsent(show.getId(), key -> new ConcurrentHashMap<>());

        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.BOOKED || seatLocks.containsKey(seat.getId())) {
                return false;
            }
        }

        for (Seat seat : seats) {
            seatLocks.put(seat.getId(), userId);
            seat.setStatus(SeatStatus.LOCKED);
        }

        scheduler.schedule(() -> unlockSeats(show, seats, userId), LOCK_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        return true;
    }

    public synchronized void unlockSeats(Show show, List<Seat> seats, String userId) {
        Map<String, String> seatLocks = lockedSeats.get(show.getId());
        if (seatLocks == null) {
            return;
        }

        for (Seat seat : seats) {
            String lockedBy = seatLocks.get(seat.getId());
            if (userId.equals(lockedBy) && seat.getStatus() == SeatStatus.LOCKED) {
                seatLocks.remove(seat.getId());
                seat.setStatus(SeatStatus.AVAILABLE);
            }
        }
    }

    public synchronized void markSeatsAsBooked(Show show, List<Seat> seats, String userId) {
        Map<String, String> seatLocks = lockedSeats.get(show.getId());
        if (seatLocks == null) {
            return;
        }

        for (Seat seat : seats) {
            String lockedBy = seatLocks.get(seat.getId());
            if (userId.equals(lockedBy)) {
                seat.setStatus(SeatStatus.BOOKED);
                seatLocks.remove(seat.getId());
            }
        }
    }

    public List<Seat> getAvailableSeats(Show show) {
        List<Seat> available = new ArrayList<>();
        for (Seat seat : show.getScreen().getSeats()) {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                available.add(seat);
            }
        }
        return available;
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}
