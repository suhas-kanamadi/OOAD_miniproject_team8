package model.catalog;

import model.observer.MovieSubject;

public class Movie extends MovieSubject {
    private final String id;
    private String title;
    private int durationInMinutes;

    public Movie(String id, String title, int durationInMinutes) {
        this.id = id;
        this.title = title;
        this.durationInMinutes = durationInMinutes;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public void updateTitle(String title) {
        this.title = title;
        notifyObservers(this);
    }

    public void updateDuration(int durationInMinutes) {
        this.durationInMinutes = durationInMinutes;
        notifyObservers(this);
    }
}
