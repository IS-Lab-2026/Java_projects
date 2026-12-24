package moviebookingsystem.dao;

import org.mindrot.jbcrypt.BCrypt;
import moviebookingsystem.database.DBConnection;
import moviebookingsystem.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class UserDAO {
    public boolean registerUser(User user) {

    String sql = "INSERT INTO users "
               + "(full_name, email, password, role) "
               + "VALUES (?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, user.getFullName());
        pst.setString(2, user.getEmail());
        String hashedPassword = BCrypt.hashpw(
    user.getPassword(),
    BCrypt.gensalt(12)
);

pst.setString(3, hashedPassword);
        pst.setString(4, user.getRole());

        int rowsInserted = pst.executeUpdate();

        return rowsInserted > 0;

    } catch (SQLException e) {

        e.printStackTrace();
        return false;
    }
}
public User loginUser(String email, String password) {

    String sql = "SELECT * FROM users WHERE email = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {

        pst.setString(1, email);

        java.sql.ResultSet rs = pst.executeQuery();

        if (rs.next()) {

            String storedPassword = rs.getString("password");

            if (BCrypt.checkpw(password, storedPassword)) {

                return new User(
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    storedPassword,
                    rs.getString("role")
                );
            }
        }

    } catch (SQLException e) {

        e.printStackTrace();
    }

    return null;
}
}