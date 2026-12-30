package connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RsvpDAO {

    /** Returns false if the user already has an RSVP for this event. */
    public boolean add(int userId, int eventId) throws SQLException {
        String check = "SELECT 1 FROM rsvps WHERE user_id = ? AND event_id = ?";
        String insert = "INSERT INTO rsvps (user_id, event_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setInt(1, userId);
                ps.setInt(2, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return false; // already RSVP'd
                }
            }
            // Throws SQLException if the event does not exist (foreign key).
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setInt(1, userId);
                ps.setInt(2, eventId);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean cancel(int userId, int eventId) throws SQLException {
        String sql = "DELETE FROM rsvps WHERE user_id = ? AND event_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, eventId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Event> getEventsForUser(int userId) throws SQLException {
        List<Event> list = new ArrayList<>();
        String sql = EventDAO.BASE_SELECT
            + "JOIN rsvps r ON r.event_id = e.id WHERE r.user_id = ? ORDER BY e.event_date";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(EventDAO.mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countForEvent(int eventId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM rsvps WHERE event_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
