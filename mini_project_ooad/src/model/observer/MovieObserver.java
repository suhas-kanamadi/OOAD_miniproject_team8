package model.observer;

import model.catalog.Movie;

public interface MovieObserver {
    void update(Movie movie);
}
