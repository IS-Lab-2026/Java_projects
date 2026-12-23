package com.kigalimarket.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:smart_market_tracker.db";
    private static boolean initialized = false;

    private DatabaseConnection() {
        // Prevent instantiation
    }

    public static synchronized Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);

        // SQLite requires foreign keys to be enabled per connection
        try (Statement pragmaStmt = conn.createStatement()) {
            pragmaStmt.execute("PRAGMA foreign_keys = ON;");
        }

        if (!initialized) {
            initializeDatabase(conn);
            initialized = true;
        }

        return conn;
    }

    public static synchronized void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection()) {
            // getConnection() automatically runs initializeDatabase(conn) on first call
            if (conn != null && !conn.isClosed()) {
                initializeDatabase(conn);
            }
        }
    }

    private static void initializeDatabase(Connection conn) throws SQLException {
        String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL
                );
                """;

        String createMarketsTable = """
                CREATE TABLE IF NOT EXISTS markets (
                    market_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    location TEXT NOT NULL
                );
                """;

        String createProductsTable = """
                CREATE TABLE IF NOT EXISTS products (
                    product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    unit TEXT NOT NULL
                );
                """;

        String createPriceRecordsTable = """
                CREATE TABLE IF NOT EXISTS price_records (
                    record_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    product_id INTEGER NOT NULL,
                    market_id INTEGER NOT NULL,
                    price REAL NOT NULL,
                    recorded_date TEXT NOT NULL,
                    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
                    FOREIGN KEY (market_id) REFERENCES markets(market_id) ON DELETE CASCADE
                );
                """;

        try (PreparedStatement stmtUsers = conn.prepareStatement(createUsersTable);
             PreparedStatement stmtMarkets = conn.prepareStatement(createMarketsTable);
             PreparedStatement stmtProducts = conn.prepareStatement(createProductsTable);
             PreparedStatement stmtPrices = conn.prepareStatement(createPriceRecordsTable)) {

            stmtUsers.executeUpdate();
            stmtMarkets.executeUpdate();
            stmtProducts.executeUpdate();
            stmtPrices.executeUpdate();
        }

        seedDefaultAdmin(conn);
    }

    private static void seedDefaultAdmin(Connection conn) throws SQLException {
        String seedAdminSql = """
                INSERT OR IGNORE INTO users (username, password, role)
                VALUES (?, ?, ?);
                """;

        try (PreparedStatement pstmt = conn.prepareStatement(seedAdminSql)) {
            pstmt.setString(1, "admin");
            pstmt.setString(2, "admin");
            pstmt.setString(3, "ADMIN");
            pstmt.executeUpdate();
        }
    }
}