package campusfix;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class TicketStore {
    private static final String SELECT = """
            SELECT id, reporter, location, category, urgency, description, reported_ms, technician,
                   status, resolved_ms, replacement_cost
            FROM fault_tickets
            """;

    FaultTicket insert(String reporter, String location, String category, String urgency,
            String description, Instant reportedAt) {
        String sql = """
                INSERT INTO fault_tickets (reporter, location, category, urgency, description, reported_ms)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseConnection.open();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            long reportedMillis = reportedAt.toEpochMilli();
            statement.setString(1, reporter);
            statement.setString(2, location);
            statement.setString(3, category);
            statement.setString(4, urgency);
            statement.setString(5, description);
            statement.setLong(6, reportedMillis);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return a ticket number.");
                }
                return new FaultTicket(displayId(keys.getLong(1)), reporter, location, category, urgency,
                        description, Instant.ofEpochMilli(reportedMillis), "", TicketStatus.OPEN, null, null);
            }
        } catch (SQLException ex) {
            throw unavailable(ex);
        }
    }

    List<FaultTicket> list(String reporter) {
        String sql = SELECT + (reporter == null ? "ORDER BY id" : "WHERE reporter = ? ORDER BY id");
        try (Connection connection = DatabaseConnection.open();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (reporter != null) {
                statement.setString(1, reporter);
            }
            try (ResultSet rows = statement.executeQuery()) {
                List<FaultTicket> tickets = new ArrayList<>();
                while (rows.next()) {
                    tickets.add(read(rows));
                }
                return List.copyOf(tickets);
            }
        } catch (SQLException ex) {
            throw unavailable(ex);
        }
    }

    FaultTicket find(String id) {
        try (Connection connection = DatabaseConnection.open();
                PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE id = ?")) {
            statement.setLong(1, databaseId(id));
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new IllegalArgumentException("Ticket not found.");
                }
                return read(rows);
            }
        } catch (SQLException ex) {
            throw unavailable(ex);
        }
    }

    void assign(String id, String technician, TicketStatus status) {
        String sql = """
                UPDATE fault_tickets SET technician = ?, status = ?
                WHERE id = ? AND status <> 'RESOLVED'
                """;
        try (Connection connection = DatabaseConnection.open();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, technician);
            statement.setString(2, status.name());
            statement.setLong(3, databaseId(id));
            requireUpdated(statement.executeUpdate());
        } catch (SQLException ex) {
            throw unavailable(ex);
        }
    }

    void resolve(String id, Instant resolvedAt, BigDecimal replacementCost) {
        String sql = """
                UPDATE fault_tickets SET status = 'RESOLVED', resolved_ms = ?, replacement_cost = ?
                WHERE id = ? AND status <> 'RESOLVED'
                """;
        try (Connection connection = DatabaseConnection.open();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, resolvedAt.toEpochMilli());
            statement.setBigDecimal(2, replacementCost);
            statement.setLong(3, databaseId(id));
            requireUpdated(statement.executeUpdate());
        } catch (SQLException ex) {
            throw unavailable(ex);
        }
    }

    private static void requireUpdated(int rows) {
        if (rows == 0) {
            throw new IllegalArgumentException("The ticket changed. Reopen the ticket list and try again.");
        }
    }

    private static FaultTicket read(ResultSet row) throws SQLException {
        long resolvedMillis = row.getLong("resolved_ms");
        Instant resolved = row.wasNull() ? null : Instant.ofEpochMilli(resolvedMillis);
        BigDecimal cost = row.getBigDecimal("replacement_cost");
        return new FaultTicket(displayId(row.getLong("id")), row.getString("reporter"),
                row.getString("location"), row.getString("category"), row.getString("urgency"),
                row.getString("description"), Instant.ofEpochMilli(row.getLong("reported_ms")),
                row.getString("technician"), TicketStatus.valueOf(row.getString("status")), resolved, cost);
    }

    private static String displayId(long id) {
        return String.format(Locale.ROOT, "CF-%03d", id);
    }

    private static long databaseId(String id) {
        if (id == null || !id.matches("CF-[0-9]+")) {
            throw new IllegalArgumentException("Invalid ticket ID.");
        }
        return Long.parseLong(id.substring(3));
    }

    private static IllegalStateException unavailable(SQLException ex) {
        return new IllegalStateException("Database operation failed: " + ex.getMessage(), ex);
    }
}
