package com.mycompany.wastecollectionmanagement;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/waste_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = ""; // Change if your MySQL root user has a password

    private static final DbConfig CONFIG = loadConfig();
    private static volatile boolean driverLoaded = false;

    private record DbConfig(String url, String user, String password) {}

    private static DbConfig loadConfig() {
        Properties props = new Properties();
        boolean loaded = false;

        Path externalPath = Path.of("db.properties");
        if (Files.isRegularFile(externalPath)) {
            try (InputStream in = Files.newInputStream(externalPath)) {
                props.load(in);
                loaded = true;
            } catch (IOException e) {
                System.err.println("Warning: could not read db.properties: " + e.getMessage());
            }
        }

        if (!loaded) {
            try (InputStream in = DBConnection.class.getResourceAsStream("/db.properties")) {
                if (in != null) {
                    props.load(in);
                    loaded = true;
                }
            } catch (IOException e) {
                System.err.println("Warning: could not read classpath db.properties: " + e.getMessage());
            }
        }

        String resolvedUrl = props.getProperty("db.url", DEFAULT_URL).trim();
        String resolvedUser = props.getProperty("db.user", DEFAULT_USER).trim();
        String resolvedPass = props.getProperty("db.password", DEFAULT_PASS);

        if (!loaded) {
            String envUrl = System.getenv("WASTE_DB_URL");
            String envUser = System.getenv("WASTE_DB_USER");
            String envPass = System.getenv("WASTE_DB_PASS");
            if (envUrl != null && !envUrl.isBlank()) resolvedUrl = envUrl.trim();
            if (envUser != null && !envUser.isBlank()) resolvedUser = envUser.trim();
            if (envPass != null) resolvedPass = envPass;
        }

        return new DbConfig(resolvedUrl, resolvedUser, resolvedPass);
    }

    private static void ensureDriverLoaded() throws SQLException {
        if (driverLoaded) {
            return;
        }
        synchronized (DBConnection.class) {
            if (driverLoaded) {
                return;
            }
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                driverLoaded = true;
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "MySQL JDBC Driver not found. Verify mysql-connector-j in pom.xml / Dependencies.", e);
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        ensureDriverLoaded();
        return DriverManager.getConnection(CONFIG.url(), CONFIG.user(), CONFIG.password());
    }

    // Quick standalone connection test before running loginframe
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Connected to: " + con.getMetaData().getURL());
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
    }
}