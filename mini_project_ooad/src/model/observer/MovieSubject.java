package model.observer;

import java.util.ArrayList;
import java.util.List;
import model.catalog.Movie;

public abstract class MovieSubject {
    private final List<MovieObserver> observers = new ArrayList<>();

    public void addObserver(MovieObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(MovieObserver observer) {
        observers.remove(observer);
    }

    protected void notifyObservers(Movie movie) {
        for (MovieObserver observer : observers) {
            observer.update(movie);
        }
    }
}
