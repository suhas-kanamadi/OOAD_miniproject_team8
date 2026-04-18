package model.iterator;

import java.util.List;
import model.catalog.Movie;

public class MovieIterator implements SimpleIterator<Movie> {
    private final List<Movie> movies;
    private int index;

    public MovieIterator(List<Movie> movies) {
        this.movies = movies;
    }

    @Override
    public boolean hasNext() {
        return index < movies.size();
    }

    @Override
    public Movie next() {
        return movies.get(index++);
    }
}
