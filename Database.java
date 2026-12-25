package com.mycompany.currencyconverter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class Database {

    // Database file name
    private static final String URL = "jdbc:sqlite:currencyconverter.db";

    // Connect to SQLite
    public static Connection connect() throws SQLException {

        Connection conn = DriverManager.getConnection(URL);

        // Enable foreign key checking
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return conn;
    }

    // Create database tables
    public static void initializeDatabase() {

        String users = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL
            )
        """;

        String currencies = """
            CREATE TABLE IF NOT EXISTS currencies (
                code TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                symbol TEXT
            )
        """;

        String rates = """
            CREATE TABLE IF NOT EXISTS exchange_rates (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                currency_code TEXT NOT NULL,
                rate_per_usd TEXT NOT NULL,
                effective_date TEXT NOT NULL,
                FOREIGN KEY (currency_code) REFERENCES currencies(code)
            )
        """;

        String history = """
            CREATE TABLE IF NOT EXISTS conversion_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount TEXT NOT NULL,
                from_currency TEXT NOT NULL,
                to_currency TEXT NOT NULL,
                exchange_rate TEXT NOT NULL,
                result TEXT NOT NULL,
                converted_at TEXT NOT NULL
            )
        """;

        String favourites = """
            CREATE TABLE IF NOT EXISTS favourite_pairs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                from_currency TEXT NOT NULL,
                to_currency TEXT NOT NULL,
                UNIQUE(from_currency, to_currency),
                FOREIGN KEY (from_currency) REFERENCES currencies(code),
                FOREIGN KEY (to_currency) REFERENCES currencies(code)
            )
        """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(users);
            stmt.execute(currencies);
            stmt.execute(rates);
            stmt.execute(history);
            stmt.execute(favourites);

            // Insert default currencies
            String insertCurrency = """
                INSERT OR IGNORE INTO currencies (code, name, symbol)
                VALUES (?, ?, ?)
            """;

            try (PreparedStatement ps =
                    conn.prepareStatement(insertCurrency)) {

                String[][] currencyList = {
                    {"USD", "US Dollar", "$"},
                    {"RWF", "Rwandan Franc", "FRw"},
                    {"EUR", "Euro", "€"},
                    {"GBP", "British Pound", "£"},
                    {"KES", "Kenyan Shilling", "KSh"},
                    {"UGX", "Ugandan Shilling", "USh"}
                };

                for (String[] currency : currencyList) {
                    ps.setString(1, currency[0]);
                    ps.setString(2, currency[1]);
                    ps.setString(3, currency[2]);
                    ps.executeUpdate();
                }
            }

            System.out.println("Database created successfully!");

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Test database connection
    public static void main(String[] args) {

        initializeDatabase();

        try (Connection conn = connect()) {
            System.out.println("SQLite connection successful!");

        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
