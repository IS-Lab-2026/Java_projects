package com.mycompany.findmyroom.controller;

import java.sql.*;
import java.util.ArrayList;

public class RoomData {

    // NEW: Save with proper columns
    public static void addRoom(String ownerName, String type, String location, String price, String phone) {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO rooms(location, price, type, owner_name, phone, is_booked) VALUES(?, ?, ?, ?, ?, FALSE)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, location);
            pst.setString(2, price);
            pst.setString(3, type);
            pst.setString(4, ownerName);
            pst.setString(5, phone);
            pst.executeUpdate();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteRoom(String location) {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "DELETE FROM rooms WHERE location = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, location);
            pst.executeUpdate();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // For View Rooms - show all nicely
    public static ArrayList<String> getAllRooms() {
        ArrayList<String> list = new ArrayList<>();
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT * FROM rooms";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                String formatted = "Owner: " + rs.getString("owner_name")
                    + " | Type: " + rs.getString("type")
                    + " | Location: " + rs.getString("location")
                    + " | Price: " + rs.getString("price") + " RWF"
                    + " | Phone: " + rs.getString("phone")
                    + " | Booked: " + (rs.getBoolean("is_booked") ? "Yes" : "No");
                list.add(formatted);
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // For Book Room ComboBox - only available rooms, just location
    public static ArrayList<String> getAvailableRooms() {
        ArrayList<String> list = new ArrayList<>();
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT location FROM rooms WHERE is_booked = FALSE";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(rs.getString("location"));
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // STEP 2: For Booking
    public static void bookRoom(String location) {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE rooms SET is_booked = TRUE WHERE location = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, location);
            pst.executeUpdate();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}