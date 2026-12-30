package connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class UserDAO {

    /** Old version without a password (used by the console Main). */
    public User register(String name, String email, String role, int campusId) throws SQLException {
        return register(name, email, "", role, campusId);
    }

    /** New version: stores the password hash too. */
    public User register(String name, String email, String passwordHash, String role, int campusId)
            throws SQLException {
        String sql = "INSERT INTO users (name, email, password_hash, role, campus_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.setString(4, role);
            ps.setInt(5, campusId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return create(keys.getInt(1), name, email, role, campusId);
            }
        }
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, role, campus_id FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(fromRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /** Returns the user only if the email AND the password hash match. */
    public Optional<User> login(String email, String passwordHash) throws SQLException {
        String sql = "SELECT id, name, email, role, campus_id FROM users "
                   + "WHERE email = ? AND password_hash = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(fromRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    private User fromRow(ResultSet rs) throws SQLException {
        return create(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("role"), rs.getInt("campus_id"));
    }

    // Creates a Student or an Organizer depending on the stored role.
    private User create(int id, String name, String email, String role, int campusId) {
        if (role.equals("ORGANIZER")) {
            return new Organizer(id, name, email, campusId);
        }
        return new Student(id, name, email, campusId);
    }
}
