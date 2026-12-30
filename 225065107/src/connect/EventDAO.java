package connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {

    // Shared SELECT: joins campuses so each event carries its campus name.
    static final String BASE_SELECT =
        "SELECT e.id, e.title, e.description, e.event_date, e.location, e.category, "
        + "e.campus_id, c.name AS campus_name, e.organizer_id "
        + "FROM events e JOIN campuses c ON e.campus_id = c.id ";

    public void add(Event e) throws SQLException {
        String sql = "INSERT INTO events (title, description, event_date, location, category, campus_id, organizer_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setDate(3, java.sql.Date.valueOf(e.getDate()));
            ps.setString(4, e.getLocation());
            ps.setString(5, e.getCategory());
            ps.setInt(6, e.getCampusId());
            ps.setInt(7, e.getOrganizerId());
            ps.executeUpdate();
        }
    }

    public List<Event> getAll() throws SQLException {
        return query("ORDER BY e.event_date");
    }

    /** Events at the user's own campus. */
    public List<Event> getByCampus(int campusId) throws SQLException {
        return query("WHERE e.campus_id = ? ORDER BY e.event_date", campusId);
    }

    /** Events at every campus except the user's own. */
    public List<Event> getOtherCampuses(int campusId) throws SQLException {
        return query("WHERE e.campus_id <> ? ORDER BY e.event_date", campusId);
    }

    public List<Event> searchByCategory(String category) throws SQLException {
        return query("WHERE LOWER(e.category) LIKE ? ORDER BY e.event_date",
                "%" + category.toLowerCase() + "%");
    }

    public List<Event> searchByDate(LocalDate date) throws SQLException {
        return query("WHERE e.event_date = ? ORDER BY e.title", date.toString());
    }

    /** An organizer can only delete events they created. */
    public boolean delete(int eventId, int organizerId) throws SQLException {
        String sql = "DELETE FROM events WHERE id = ? AND organizer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, organizerId);
            return ps.executeUpdate() > 0;
        }
    }

    // Runs BASE_SELECT plus the given WHERE/ORDER BY clause.
    private List<Event> query(String clause, Object... params) throws SQLException {
        List<Event> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SELECT + clause)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    static Event mapRow(ResultSet rs) throws SQLException {
        return new Event(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getDate("event_date").toLocalDate(),
            rs.getString("location"),
            rs.getString("category"),
            rs.getInt("campus_id"),
            rs.getString("campus_name"),
            rs.getInt("organizer_id"));
    }
}