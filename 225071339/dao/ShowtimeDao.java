package moviebookingsystem.dao;

import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.ShowTime;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ShowtimeDao {

    // Add a new showtime
    public boolean addShowtime(ShowTime showtime) {
        String sql = "INSERT INTO showtimes "
                   + "(movie_id, hall_id, show_date, show_time, ticket_price) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, showtime.getMovieId());
            pst.setInt(2, showtime.getHallId());
            pst.setDate(3, showtime.getShowDate());
            pst.setTime(4, showtime.getShowTime());
            pst.setBigDecimal(5, showtime.getTicketPrice());

            int rowsInserted = pst.executeUpdate();

            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all showtimes
    public List<ShowTime> getAllShowtimes() {
        List<ShowTime> showtimes = new ArrayList<>();

        String sql = "SELECT * FROM showtimes";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                ShowTime showtime = new ShowTime(
                    rs.getInt("showtime_id"),
                    rs.getInt("movie_id"),
                    rs.getInt("hall_id"),
                    rs.getDate("show_date"),
                    rs.getTime("show_time"),
                    rs.getBigDecimal("ticket_price")
                );

                showtimes.add(showtime);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return showtimes;
    }
    public boolean updateShowtime(ShowTime showtime) {
    String sql = "UPDATE showtimes SET movie_id=?, hall_id=?, "
               + "show_date=?, show_time=?, ticket_price=? "
               + "WHERE showtime_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, showtime.getMovieId());
        pst.setInt(2, showtime.getHallId());
        pst.setDate(3, showtime.getShowDate());
        pst.setTime(4, showtime.getShowTime());
        pst.setBigDecimal(5, showtime.getTicketPrice());
        pst.setInt(6, showtime.getShowtimeId());

        int rowsUpdated = pst.executeUpdate();

        return rowsUpdated > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    public boolean deleteShowtime(int showtimeId) {
    String sql = "DELETE FROM showtimes WHERE showtime_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, showtimeId);

        int rowsDeleted = pst.executeUpdate();

        return rowsDeleted > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}
