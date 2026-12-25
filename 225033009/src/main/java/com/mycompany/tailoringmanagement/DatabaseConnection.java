
package com.mycompany.tailoringmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/tailoring_management";

    private static final String USER = "tailoring_app";

    private static final String PASSWORD =
        System.getenv("TAILORING_DB_PASSWORD");

    public static Connection getConnection()
            throws SQLException {

        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException(
                "Database password is not configured."
            );
        }

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }
}
