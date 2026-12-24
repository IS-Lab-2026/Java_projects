package com.mycompany.mudiclinic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    
    // THIS is the correct Java connection URL
    private static final String URL = "jdbc:mysql://localhost:3306/mudi_clinic?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found! Check if the JAR is in Libraries.");
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("SUCCESS: MUDI CLINIC database connected!");
            }
        } catch (SQLException e) {
            System.out.println("FAILED: Connection error:");
            e.printStackTrace();
        }
    }
}