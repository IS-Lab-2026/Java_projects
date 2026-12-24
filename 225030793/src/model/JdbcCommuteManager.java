/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gueest
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
public class JdbcCommuteManager implements CommuteRepository{
    private final String jdbcUrl;
    private final String username;
    private final String password;

    public JdbcCommuteManager(String jdbcUrl, String username, String password) {
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
        initSchema();
    }

    private Connection getConnection() throws SQLException {
        if (username == null || username.isBlank()) {
            return DriverManager.getConnection(jdbcUrl);
        }
        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    private void initSchema() {
        String createRoutes = """
            CREATE TABLE IF NOT EXISTS routes (
                id INT AUTO_INCREMENT PRIMARY KEY,
                origin VARCHAR(120) NOT NULL,
                destination VARCHAR(120) NOT NULL,
                one_way_fare_rwf DOUBLE NOT NULL,
                payment_method VARCHAR(30) NOT NULL,
                date_added VARCHAR(30) NOT NULL
            )
            """;

        String createTrips = """
            CREATE TABLE IF NOT EXISTS trips (
                id INT AUTO_INCREMENT PRIMARY KEY,
                date_time VARCHAR(40) NOT NULL,
                route_label VARCHAR(200) NOT NULL,
                fare_rwf DOUBLE NOT NULL,
                payment_method VARCHAR(30) NOT NULL,
                note VARCHAR(255)
            )
            """;

        String createBudget = """
            CREATE TABLE IF NOT EXISTS budget_settings (
                id INT PRIMARY KEY,
                monthly_budget_rwf DOUBLE
            )
            """;

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(createRoutes);
            st.execute(createTrips);
            st.execute(createBudget);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    @Override
    public List<RoutePreset> getRoutes() {
        List<RoutePreset> routes = new ArrayList<>();
        String sql = "SELECT origin, destination, one_way_fare_rwf, payment_method, date_added FROM routes ORDER BY id ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                routes.add(new RoutePreset(
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getDouble("one_way_fare_rwf"),
                        rs.getString("payment_method"),
                        rs.getString("date_added")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load routes", e);
        }
        return routes;
    }

    @Override
    public void addRoute(RoutePreset route) {
        String sql = """
            INSERT INTO routes (origin, destination, one_way_fare_rwf, payment_method, date_added)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, route.getOrigin());
            ps.setString(2, route.getDestination());
            ps.setDouble(3, route.getOneWayFareRwf());
            ps.setString(4, route.getPaymentMethod());
            ps.setString(5, route.getDateAdded());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert route", e);
        }
    }

    @Override
    public void deleteRoute(int index) {
        List<RoutePreset> current = getRoutes();
        if (index < 0 || index >= current.size()) {
            return;
        }

        // Fetch ordered IDs so index-based UI deletion stays aligned
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM routes ORDER BY id ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to read route IDs", e);
        }

        int targetId = ids.get(index);
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM routes WHERE id = ?")) {
            ps.setInt(1, targetId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete route", e);
        }
    }

    @Override
    public List<TripRecord> getTrips() {
        List<TripRecord> trips = new ArrayList<>();
        String sql = "SELECT date_time, route_label, fare_rwf, payment_method, note FROM trips ORDER BY id ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trips.add(new TripRecord(
                        rs.getString("date_time"),
                        rs.getString("route_label"),
                        rs.getDouble("fare_rwf"),
                        rs.getString("payment_method"),
                        rs.getString("note")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load trips", e);
        }
        return trips;
    }

    @Override
    public void addTrip(TripRecord trip) {
        String sql = """
            INSERT INTO trips (date_time, route_label, fare_rwf, payment_method, note)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trip.getDateTime());
            ps.setString(2, trip.getRouteLabel());
            ps.setDouble(3, trip.getFareRwf());
            ps.setString(4, trip.getPaymentMethod());
            ps.setString(5, trip.getNote());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert trip", e);
        }
    }

    @Override
    public Double getMonthlyBudget() {
        String sql = "SELECT monthly_budget_rwf FROM budget_settings WHERE id = 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double val = rs.getDouble("monthly_budget_rwf");
                return rs.wasNull() ? null : val;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load budget", e);
        }
    }

    @Override
    public void setMonthlyBudget(Double budget) {
        String upsertSql = """
            INSERT INTO budget_settings (id, monthly_budget_rwf)
            VALUES (1, ?)
            ON DUPLICATE KEY UPDATE monthly_budget_rwf = VALUES(monthly_budget_rwf)
            """;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(upsertSql)) {
            if (budget == null) {
                ps.setNull(1, Types.DOUBLE);
            } else {
                ps.setDouble(1, budget);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save budget", e);
        }
    }
    
}
