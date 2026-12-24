package com.notes.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for persisting and querying notes in SQLite.
 */
public class NoteDao {

    private final DatabaseManager dbManager;

    public NoteDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public List<Note> findByUserId(long userId) throws SQLException {
        String sql = "SELECT id, user_id, title, content, summary, created_at "
                + "FROM notes WHERE user_id = ? ORDER BY id DESC";
        List<Note> notes = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notes.add(new Note(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("summary"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
        return notes;
    }

    public Note save(Note note) throws SQLException {
        if (note.getUserId() <= 0) {
            throw new IllegalArgumentException("Note must belong to a valid user.");
        }
        String title = note.getTitle().isBlank() ? Note.deriveTitle(note.getContent()) : note.getTitle();
        note.setTitle(title);

        if (note.getId() <= 0) {
            String createdAt = Instant.now().toString();
            String sql = "INSERT INTO notes (user_id, title, content, summary, created_at) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, note.getUserId());
                ps.setString(2, title);
                ps.setString(3, note.getContent());
                ps.setString(4, note.getSummary());
                ps.setString(5, createdAt);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        note.setId(keys.getLong(1));
                    }
                }
                note.setCreatedAt(createdAt);
                return note;
            }
        }

        String sql = "UPDATE notes SET title = ?, content = ?, summary = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, note.getContent());
            ps.setString(3, note.getSummary());
            ps.setLong(4, note.getId());
            ps.setLong(5, note.getUserId());
            ps.executeUpdate();
            return note;
        }
    }

    public boolean deleteById(long noteId, long userId) throws SQLException {
        String sql = "DELETE FROM notes WHERE id = ? AND user_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, noteId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
