package com.studymate.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final String URL = loadUrl();

    private DatabaseConnection() { }

    private static String loadUrl() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input != null) properties.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read db.properties", ex);
        }
        return properties.getProperty("db.url", "jdbc:sqlite:data/studymate.db");
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            if (URL.startsWith("jdbc:sqlite:")) {
                String dbPath = URL.substring("jdbc:sqlite:".length());
                Path parent = Path.of(dbPath).toAbsolutePath().getParent();
                if (parent != null) {
                    try { Files.createDirectories(parent); }
                    catch (IOException ex) { throw new SQLException("Cannot create database folder", ex); }
                }
            }
            Connection connection = DriverManager.getConnection(URL);
            try (java.sql.Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (ClassNotFoundException ex) {
            throw new SQLException("SQLite JDBC driver was not found. Reload Maven dependencies.", ex);
        }
    }
}
