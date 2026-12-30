package connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Connects to MySQL (XAMPP / MySQL Server) and creates the database and tables on first run. */
public class DatabaseConnection {

    // Change USER and PASSWORD to match your MySQL setup.
    // XAMPP default: user "root" with an EMPTY password.
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "connectwithus";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/" + DB_NAME;
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }

    public static void initialize() throws SQLException {
        // Step 1: create the database if it does not exist yet.
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement st = conn.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        }

        // Step 2: create the tables.
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS campuses ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL UNIQUE, "
                    + "location VARCHAR(100) NOT NULL"
                    + ") ENGINE=InnoDB");

            st.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "email VARCHAR(150) NOT NULL UNIQUE, "
                    + "password_hash VARCHAR(64) NOT NULL DEFAULT '', "
                    + "role ENUM('STUDENT', 'ORGANIZER') NOT NULL, "
                    + "campus_id INT NOT NULL, "
                    + "FOREIGN KEY (campus_id) REFERENCES campuses(id)"
                    + ") ENGINE=InnoDB");

            st.execute("CREATE TABLE IF NOT EXISTS events ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "title VARCHAR(150) NOT NULL, "
                    + "description TEXT, "
                    + "event_date DATE NOT NULL, "
                    + "location VARCHAR(150) NOT NULL, "
                    + "category VARCHAR(50) NOT NULL, "
                    + "campus_id INT NOT NULL, "
                    + "organizer_id INT NOT NULL, "
                    + "FOREIGN KEY (campus_id) REFERENCES campuses(id), "
                    + "FOREIGN KEY (organizer_id) REFERENCES users(id)"
                    + ") ENGINE=InnoDB");

            st.execute("CREATE TABLE IF NOT EXISTS rsvps ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "user_id INT NOT NULL, "
                    + "event_id INT NOT NULL, "
                    + "UNIQUE (user_id, event_id), "
                    + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE"
                    + ") ENGINE=InnoDB");

            // An older users table may not have the password column yet: add it.
            try {
                st.execute("ALTER TABLE users ADD COLUMN password_hash VARCHAR(64) NOT NULL DEFAULT ''");
            } catch (SQLException e) {
                // the column already exists - nothing to do
            }

            // Sample campuses the first time the program runs.
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM campuses")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO campuses (name, location) VALUES "
                            + "('North Campus', 'North District'),"
                            + "('South Campus', 'South District'),"
                            + "('Riverside Campus', 'Riverside')");
                }
            }
        }
    }
}
