package connect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO = Data Access Object: all database code for campuses lives here. */
public class CampusDAO {

    public List<Campus> getAll() throws SQLException {
        List<Campus> list = new ArrayList<>();
        String sql = "SELECT id, name, location FROM campuses ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Campus(rs.getInt("id"), rs.getString("name"), rs.getString("location")));
            }
        }
        return list;
    }

    public void add(String name, String location) throws SQLException {
        String sql = "INSERT INTO campuses (name, location) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, location);
            ps.executeUpdate();
        }
    }
}
