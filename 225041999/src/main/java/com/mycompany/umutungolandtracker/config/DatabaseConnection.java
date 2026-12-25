package com.mycompany.umutungolandtracker.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/umutungo_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";

    // Temporary local fallback; remove before pushing to GitHub or submitting.
    private static final String DEFAULT_PASSWORD = "Sonia12ruti#";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String password = System.getProperty("UMUTUNGO_DB_PASSWORD");

        if (password == null || password.isBlank()) {
            password = System.getenv("UMUTUNGO_DB_PASSWORD");
        }

        if (password == null || password.isBlank()) {
            password = DEFAULT_PASSWORD;
        }

        return DriverManager.getConnection(URL, USER, password);
    }
}
