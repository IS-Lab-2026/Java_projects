package campusfix;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL =
            "jdbc:mariadb://127.0.0.1:3306/campusfix_db?sslMode=disable&connectTimeout=5000&socketTimeout=5000";
    private static final String USER = System.getProperty("campusfix.db.user", "campusfix_app");

    private DatabaseConnection() {
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection(URL, USER, "");
    }

    static boolean isAvailable() {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM fault_tickets LIMIT 1")) {
            statement.execute();
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM fault_tickets");
             ResultSet result = statement.executeQuery()) {
            result.next();
            System.out.println("Connected to campusfix_db. Saved tickets: " + result.getLong(1));
        }
    }
}
