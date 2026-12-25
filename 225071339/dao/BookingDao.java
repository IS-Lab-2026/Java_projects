package moviebookingsystem.dao;

import java.sql.Statement;
import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.Booking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {

    // Add a new booking
    public boolean addBooking(Booking booking) {

        String sql = "INSERT INTO bookings "
                   + "(user_id, showtime_id, total_amount, booking_status) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, booking.getUserId());
            pst.setInt(2, booking.getShowtimeId());
            pst.setBigDecimal(3, booking.getTotalAmount());
            pst.setString(4, booking.getBookingStatus());

            int rowsInserted = pst.executeUpdate();

            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all bookings
    public List<Booking> getAllBookings() {

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Booking booking = new Booking(
                    rs.getInt("booking_id"),
                    rs.getInt("user_id"),
                    rs.getInt("showtime_id"),
                    rs.getTimestamp("booking_date"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("booking_status")
                );

                bookings.add(booking);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    // Update an existing booking
    public boolean updateBooking(Booking booking) {

        String sql = "UPDATE bookings SET user_id=?, showtime_id=?, "
                   + "total_amount=?, booking_status=? "
                   + "WHERE booking_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, booking.getUserId());
            pst.setInt(2, booking.getShowtimeId());
            pst.setBigDecimal(3, booking.getTotalAmount());
            pst.setString(4, booking.getBookingStatus());
            pst.setInt(5, booking.getBookingId());

            int rowsUpdated = pst.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a booking
    public boolean deleteBooking(int bookingId) {

        String sql = "DELETE FROM bookings WHERE booking_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookingId);

            int rowsDeleted = pst.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
public List<Booking> getBookingsByUserId(int userId) {

    List<Booking> bookings = new ArrayList<>();

    String sql = "SELECT * FROM bookings WHERE user_id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, userId);

        try (ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Booking booking = new Booking(
                    rs.getInt("booking_id"),
                    rs.getInt("user_id"),
                    rs.getInt("showtime_id"),
                    rs.getTimestamp("booking_date"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("booking_status")
                );

                bookings.add(booking);
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return bookings;
}

public int addBookingAndGetId(Booking booking) {

    String sql = "INSERT INTO bookings "
               + "(user_id, showtime_id, total_amount, booking_status) "
               + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

        pst.setInt(1, booking.getUserId());
        pst.setInt(2, booking.getShowtimeId());
        pst.setBigDecimal(3, booking.getTotalAmount());
        pst.setString(4, booking.getBookingStatus());

        int rows = pst.executeUpdate();

        if (rows > 0) {
            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return -1;
}

}
