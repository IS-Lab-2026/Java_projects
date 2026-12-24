package com.notes.model;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite database connections and schema initialization.
 */
public class DatabaseManager {

    private static final String DEFAULT_DB_DIR =
            System.getProperty("user.home") + File.separator + ".ainotesummarizer";
    private static final String DEFAULT_JDBC_URL =
            "jdbc:sqlite:" + DEFAULT_DB_DIR + File.separator + "ainotes.db";

    private final String jdbcUrl;

    public DatabaseManager() {
        this(DEFAULT_JDBC_URL);
        File dir = new File(DEFAULT_DB_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("Failed to create database directory: " + DEFAULT_DB_DIR);
        }
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return connection;
    }

    public void initializeSchema() throws SQLException {
        String createUsersTable = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    password_hash TEXT NOT NULL,
                    created_at TEXT NOT NULL
                );
                """;

        String createNotesTable = """
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    content TEXT NOT NULL,
                    summary TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
                """;

        try (Connection connection = getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createNotesTable);
        }
    }
}
