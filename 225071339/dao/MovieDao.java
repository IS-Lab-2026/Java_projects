package moviebookingsystem.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class MovieDao {
public boolean addMovie(Movie movie) {

    String sql = "INSERT INTO movies "
               + "(title, genre, duration, description) "
               + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, movie.getTitle());
        pst.setString(2, movie.getGenre());
        pst.setInt(3, movie.getDuration());
        pst.setString(4, movie.getDescription());

        int rowsInserted = pst.executeUpdate();

        return rowsInserted > 0;

    } catch (SQLException e) {

        e.printStackTrace();
        return false;
    }
}
public List<Movie> getAllMovies() {

    List<Movie> movies = new ArrayList<>();

    String sql = "SELECT * FROM movies";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {

            Movie movie = new Movie(
                rs.getInt("movie_id"),
                rs.getString("title"),
                rs.getString("genre"),
                rs.getInt("duration"),
                rs.getString("description")
            );

            movies.add(movie);
        }

    } catch (SQLException e) {

        e.printStackTrace();
    }

    return movies;
}
public boolean updateMovie(Movie movie) {
    String sql = "UPDATE movies SET title=?, genre=?, duration=?, description=? WHERE movie_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, movie.getTitle());
        pst.setString(2, movie.getGenre());
        pst.setInt(3, movie.getDuration());
        pst.setString(4, movie.getDescription());
        pst.setInt(5, movie.getMovieId());

        int rowsUpdated = pst.executeUpdate();

        return rowsUpdated > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
public boolean deleteMovie(int movieId) {
    String sql = "DELETE FROM movies WHERE movie_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, movieId);

        int rowsDeleted = pst.executeUpdate();

        return rowsDeleted > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}