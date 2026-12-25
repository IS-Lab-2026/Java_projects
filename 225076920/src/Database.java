
import java.sql.*;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL =
            "jdbc:sqlite:../campusconnect.db";

    // DATABASE CONNECTION
    public static Connection connect() throws SQLException {

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite driver not found.", e);
        }

        Connection connection =
                DriverManager.getConnection(URL);

        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    // INITIALIZE DATABASE
    public static void initializeDatabase() {

        String organizerTable = """
            CREATE TABLE IF NOT EXISTS organizers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String eventTable = """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                organizer_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                event_date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT NOT NULL,
                venue TEXT NOT NULL,
                image_path TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (organizer_id)
                    REFERENCES organizers(id)
            )
        """;

        String attendanceTable = """
            CREATE TABLE IF NOT EXISTS attendance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                event_id INTEGER NOT NULL,
                student_name TEXT NOT NULL,
                student_email TEXT NOT NULL,
                registered_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                UNIQUE(event_id, student_email),
                FOREIGN KEY (event_id)
                    REFERENCES events(id) ON DELETE CASCADE
            )
        """;

        try (
            Connection con = connect();
            Statement st = con.createStatement()
        ) {

            st.execute(organizerTable);
            st.execute(eventTable);
            st.execute(attendanceTable);

            System.out.println(
                "Database initialized successfully!"
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // PASSWORD HASHING
    private static String hashPassword(
            String password, byte[] salt) throws Exception {

        KeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            120000,
            256
        );

        SecretKeyFactory factory =
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );

        byte[] hash =
            factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(hash);
    }

    // ORGANIZER REGISTRATION
    public static boolean registerOrganizer(
            String name, String email, String password) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        try {

            String hash = hashPassword(password, salt);

            String encodedSalt =
                Base64.getEncoder().encodeToString(salt);

            String sql = """
                INSERT INTO organizers
                (full_name, email, password_hash, salt)
                VALUES (?, ?, ?, ?)
            """;

            try (
                Connection con = connect();
                PreparedStatement ps = con.prepareStatement(sql)
            ) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, hash);
                ps.setString(4, encodedSalt);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // ORGANIZER LOGIN
    public static String loginOrganizer(
            String email, String password) {

        String sql = """
            SELECT full_name, password_hash, salt
            FROM organizers WHERE email = ?
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    byte[] salt = Base64.getDecoder().decode(
                        rs.getString("salt")
                    );

                    String enteredHash =
                        hashPassword(password, salt);

                    byte[] stored = Base64.getDecoder().decode(
                        rs.getString("password_hash")
                    );

                    byte[] entered =
                        Base64.getDecoder().decode(enteredHash);

                    if (MessageDigest.isEqual(stored, entered)) {
                        return rs.getString("full_name");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    // GET ORGANIZER ID
    public static int getOrganizerId(String email) {

        String sql =
            "SELECT id FROM organizers WHERE email = ?";

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // CREATE EVENT
    public static boolean createEvent(
            int organizerId,
            String title,
            String description,
            String category,
            String eventDate,
            String startTime,
            String endTime,
            String venue,
            String imagePath) {

        String sql = """
            INSERT INTO events (
                organizer_id, title, description, category,
                event_date, start_time, end_time, venue, image_path
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, organizerId);
            ps.setString(2, title);
            ps.setString(3, description);
            ps.setString(4, category);
            ps.setString(5, eventDate);
            ps.setString(6, startTime);
            ps.setString(7, endTime);
            ps.setString(8, venue);
            ps.setString(9, imagePath);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GET ALL PUBLISHED EVENTS
    public static List<Event> getAllEvents() {

        List<Event> events = new ArrayList<>();

        String sql = """
            SELECT * FROM events
            ORDER BY event_date ASC, start_time ASC
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                events.add(new Event(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("category"),
                    rs.getString("event_date"),
                    rs.getString("start_time"),
                    rs.getString("end_time"),
                    rs.getString("venue"),
                    rs.getString("image_path")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    // GET ONE EVENT
    public static Event getEventById(int eventId) {

        String sql = "SELECT * FROM events WHERE id = ?";

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, eventId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getString("event_date"),
                        rs.getString("start_time"),
                        rs.getString("end_time"),
                        rs.getString("venue"),
                        rs.getString("image_path")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // STUDENT ATTENDANCE REGISTRATION
    public static boolean registerAttendance(
            int eventId,
            String studentName,
            String studentEmail) {

        String sql = """
            INSERT INTO attendance
            (event_id, student_name, student_email)
            VALUES (?, ?, ?)
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, eventId);
            ps.setString(2, studentName);
            ps.setString(3, studentEmail.toLowerCase());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            if (e.getErrorCode() == 19) {
                System.out.println(
                    "This student has already registered."
                );
            } else {
                e.printStackTrace();
            }

            return false;
        }
    }

    // GET ATTENDANCE COUNT
    public static int getAttendanceCount(int eventId) {

        String sql =
            "SELECT COUNT(*) FROM attendance WHERE event_id = ?";

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, eventId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // GET EVENTS BELONGING TO ONE ORGANIZER
    public static List<Event> getEventsByOrganizer(
            int organizerId) {

        List<Event> events = new ArrayList<>();

        String sql = """
            SELECT * FROM events
            WHERE organizer_id = ?
            ORDER BY event_date ASC, start_time ASC
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, organizerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    events.add(new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getString("event_date"),
                        rs.getString("start_time"),
                        rs.getString("end_time"),
                        rs.getString("venue"),
                        rs.getString("image_path")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    // GET ATTENDANCE RECORDS FOR ONE EVENT
    public static List<AttendanceRecord> getAttendanceForEvent(
            int eventId) {

        List<AttendanceRecord> records = new ArrayList<>();

        String sql = """
            SELECT student_name, student_email, registered_at
            FROM attendance
            WHERE event_id = ?
            ORDER BY registered_at DESC
        """;

        try (
            Connection con = connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, eventId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new AttendanceRecord(
                        rs.getString("student_name"),
                        rs.getString("student_email"),
                        rs.getString("registered_at")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

}
