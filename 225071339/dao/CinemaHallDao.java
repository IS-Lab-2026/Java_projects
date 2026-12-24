/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package moviebookingsystem.dao;

import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.CinemaHall;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CinemaHallDao {

    // ADD CINEMA HALL
    public boolean addCinemaHall(CinemaHall hall) {

        String sql = "INSERT INTO cinema_halls (hall_name) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, hall.getHallName());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL CINEMA HALLS
    public List<CinemaHall> getAllCinemaHalls() {

        List<CinemaHall> halls = new ArrayList<>();

        String sql = "SELECT * FROM cinema_halls";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                CinemaHall hall = new CinemaHall(
                    rs.getInt("hall_id"),
                    rs.getString("hall_name")
                );

                halls.add(hall);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return halls;
    }

    // UPDATE CINEMA HALL
    public boolean updateCinemaHall(CinemaHall hall) {

        String sql = "UPDATE cinema_halls SET hall_name=? WHERE hall_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, hall.getHallName());
            pst.setInt(2, hall.getHallId());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE CINEMA HALL
    public boolean deleteCinemaHall(int hallId) {

        String sql = "DELETE FROM cinema_halls WHERE hall_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, hallId);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
