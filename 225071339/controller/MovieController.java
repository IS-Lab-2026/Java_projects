package moviebookingsystem.controller;

import moviebookingsystem.dao.MovieDao;
import moviebookingsystem.model.Movie;
import java.util.List;

public class MovieController {

    private MovieDao movieDao;

    public MovieController() {
        movieDao = new MovieDao();
    }

    public boolean addMovie(Movie movie) {
        return movieDao.addMovie(movie);
    }

    public List<Movie> getAllMovies() {
        return movieDao.getAllMovies();
    }

    public boolean updateMovie(Movie movie) {
        return movieDao.updateMovie(movie);
    }

    public boolean deleteMovie(int movieId) {
        return movieDao.deleteMovie(movieId);
    }
}