package model.observer;

import model.catalog.Movie;
import model.catalog.User;

public class UserObserver implements MovieObserver {
    private final User user;

    public UserObserver(User user) {
        this.user = user;
    }

    @Override
    public void update(Movie movie) {
        System.out.println("Notification for " + user.getName() + ": Movie updated -> " + movie.getTitle());
    }
}
