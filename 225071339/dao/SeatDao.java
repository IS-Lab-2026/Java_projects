/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package moviebookingsystem.dao;
import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.Seat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Ines
 */
public class SeatDao {
    public boolean addSeat(Seat seat) {
    String sql = "INSERT INTO seats (hall_id, seat_number) VALUES (?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, seat.getHallId());
        pst.setString(2, seat.getSeatNumber());

        int rowsInserted = pst.executeUpdate();

        return rowsInserted > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    public List<Seat> getAllSeats() {
    List<Seat> seats = new ArrayList<>();

    String sql = "SELECT * FROM seats";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            Seat seat = new Seat(
                rs.getInt("seat_id"),
                rs.getInt("hall_id"),
                rs.getString("seat_number")
            );

            seats.add(seat);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return seats;
}
    public boolean updateSeat(Seat seat) {
    String sql = "UPDATE seats SET hall_id=?, seat_number=? WHERE seat_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, seat.getHallId());
        pst.setString(2, seat.getSeatNumber());
        pst.setInt(3, seat.getSeatId());

        int rowsUpdated = pst.executeUpdate();

        return rowsUpdated > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    public boolean deleteSeat(int seatId) {
    String sql = "DELETE FROM seats WHERE seat_id=?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setInt(1, seatId);

        int rowsDeleted = pst.executeUpdate();

        return rowsDeleted > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
}
