package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.catalog.Movie;
import model.catalog.Show;
import model.iterator.MovieIterator;
import model.iterator.SimpleIterator;
import model.service.MovieBookingService;

public class MovieController {
    private final MovieBookingService service;

    public MovieController(MovieBookingService service) {
        this.service = service;
    }

    public List<Movie> browseMovies() {
        List<Movie> movies = service.getAllMovies();
        List<Movie> ordered = new ArrayList<>();
        SimpleIterator<Movie> iterator = new MovieIterator(movies);
        while (iterator.hasNext()) {
            ordered.add(iterator.next());
        }
        return ordered;
    }

    public List<Show> browseShows() {
        return service.getAllShows();
    }

    public List<Show> searchShows(String movieName, String cityName) {
        return service.findShows(movieName, cityName);
    }

    public Optional<Show> getShow(String showId) {
        return service.findShowById(showId);
    }
}
