
package com.librarysystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/library_system";

    private static final String USER =
            System.getenv("LIBRARY_DB_USER");

    private static final String PASSWORD =
            System.getenv("LIBRARY_DB_PASSWORD");

    public static Connection getConnection() {

        try {
            if (USER == null || PASSWORD == null) {
                throw new SQLException(
                        "Database environment variables are not configured.");
            }

            Connection con = DriverManager.getConnection(
                    URL, USER, PASSWORD);

            return con;

        } catch (SQLException e) {
            System.out.println("Database connection failed: "
                    + e.getMessage());

            return null;
        }
    }
}
