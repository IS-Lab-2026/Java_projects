
package com.smartbiz.db;

import java.sql.SQLException;

public class TestDBConnection {

    public static void main(String[] args) {

        try {
            DBConnection.testConnection();

            System.out.println("================================");
            System.out.println("SMARTBIZ DATABASE CONNECTED!");
            System.out.println("Database: smartbiz_db");
            System.out.println("Connection successful!");
            System.out.println("================================");

        } catch (SQLException e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            e.printStackTrace();
        }
    }
}
