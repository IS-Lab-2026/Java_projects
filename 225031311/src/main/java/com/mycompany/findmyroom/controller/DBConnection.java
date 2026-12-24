
package com.mycompany.findmyroom.controller;


import com.mycompany.findmyroom.controller.DBConnection;
import java.sql.*;
import javax.swing.*;



public class DBConnection {
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/findmyroom_db",
                "root",
                "Mjules@1122");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}