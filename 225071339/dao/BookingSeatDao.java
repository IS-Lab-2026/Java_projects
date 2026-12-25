
package moviebookingsystem.dao;

import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.BookingSeat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BookingSeatDao {

    // Add a seat to a booking
    public boolean addBookingSeat(BookingSeat bookingSeat) {

        String sql = "INSERT INTO booking_seats "
                   + "(booking_id, seat_id, showtime_id) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookingSeat.getBookingId());
            pst.setInt(2, bookingSeat.getSeatId());
            pst.setInt(3, bookingSeat.getShowtimeId());

            int rowsInserted = pst.executeUpdate();

            System.out.println("Booking ID: " + bookingSeat.getBookingId());
            System.out.println("Seat ID: " + bookingSeat.getSeatId());
            System.out.println("Showtime ID: " + bookingSeat.getShowtimeId());
            System.out.println("Rows inserted: " + rowsInserted);

            return rowsInserted > 0;

        } catch (SQLException e) {
            System.out.println("ERROR SAVING BOOKING SEAT:");
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve all booking-seat records
    public List<BookingSeat> getAllBookingSeats() {

        List<BookingSeat> bookingSeats = new ArrayList<>();

        String sql = "SELECT * FROM booking_seats";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                BookingSeat bookingSeat = new BookingSeat(
                    rs.getInt("booking_id"),
                    rs.getInt("seat_id"),
                    rs.getInt("showtime_id")
                );

                bookingSeats.add(bookingSeat);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookingSeats;
    }

    // Update a booking-seat record
    public boolean updateBookingSeat(
            BookingSeat bookingSeat, int oldSeatId) {

        String sql = "UPDATE booking_seats "
                   + "SET seat_id=?, showtime_id=? "
                   + "WHERE booking_id=? AND seat_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookingSeat.getSeatId());
            pst.setInt(2, bookingSeat.getShowtimeId());
            pst.setInt(3, bookingSeat.getBookingId());
            pst.setInt(4, oldSeatId);

            int rowsUpdated = pst.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a booking-seat record
    public boolean deleteBookingSeat(int bookingId, int seatId) {

        String sql = "DELETE FROM booking_seats "
                   + "WHERE booking_id=? AND seat_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookingId);
            pst.setInt(2, seatId);

            int rowsDeleted = pst.executeUpdate();

            return rowsDeleted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}



