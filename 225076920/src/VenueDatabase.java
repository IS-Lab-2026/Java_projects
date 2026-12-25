
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VenueDatabase {

    // INITIALIZE VENUE DATABASE
    public static void initialize() {

        String venueTable = """
            CREATE TABLE IF NOT EXISTS venues (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                location TEXT NOT NULL,
                description TEXT NOT NULL,
                capacity INTEGER NOT NULL,
                facilities TEXT NOT NULL
            )
        """;

        String bookingTable = """
            CREATE TABLE IF NOT EXISTS venue_bookings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                venue_id INTEGER NOT NULL,
                event_id INTEGER NOT NULL,
                organizer_id INTEGER NOT NULL,
                booking_date TEXT NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT NOT NULL,
                status TEXT DEFAULT 'PENDING',
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

                FOREIGN KEY (venue_id)
                    REFERENCES venues(id),

                FOREIGN KEY (event_id)
                    REFERENCES events(id),

                FOREIGN KEY (organizer_id)
                    REFERENCES organizers(id)
            )
        """;

        try (
            Connection con = Database.connect();
            Statement st = con.createStatement()
        ) {

            st.execute(venueTable);
            st.execute(bookingTable);

            seedVenues(con);

            System.out.println(
                "Venue database initialized successfully!"
            );

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // INSERT SAMPLE VENUES
    private static void seedVenues(Connection con)
            throws SQLException {

        String check = "SELECT COUNT(*) FROM venues";

        try (
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(check)
        ) {

            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String sql = """
            INSERT INTO venues
            (name, location, description, capacity, facilities)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            addVenue(ps,
                "Main Auditorium",
                "Main Campus",
                "Large venue suitable for conferences and major events.",
                500,
                "Projector, Sound System, Stage, Chairs"
            );

            addVenue(ps,
                "Conference Room",
                "Administration Block",
                "A professional space for meetings and workshops.",
                80,
                "Projector, Wi-Fi, Tables, Chairs"
            );

            addVenue(ps,
                "Computer Laboratory",
                "ICT Building",
                "Computer laboratory suitable for technology activities.",
                40,
                "Computers, Internet, Projector"
            );

            ps.executeBatch();
        }
    }

    private static void addVenue(
            PreparedStatement ps,
            String name,
            String location,
            String description,
            int capacity,
            String facilities) throws SQLException {

        ps.setString(1, name);
        ps.setString(2, location);
        ps.setString(3, description);
        ps.setInt(4, capacity);
        ps.setString(5, facilities);

        ps.addBatch();
    }

    // GET ALL VENUES
    public static List<Venue> getAllVenues() {

        List<Venue> venues = new ArrayList<>();

        String sql = "SELECT * FROM venues ORDER BY name";

        try (
            Connection con = Database.connect();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                venues.add(new Venue(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("location"),
                    rs.getString("description"),
                    rs.getInt("capacity"),
                    rs.getString("facilities")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return venues;
    }

    // CREATE BOOKING REQUEST
    public static boolean createBooking(
            int venueId,
            int eventId,
            int organizerId,
            String date,
            String startTime,
            String endTime) {

        if (startTime.compareTo(endTime) >= 0) {
            return false;
        }

        String conflictSql = """
            SELECT COUNT(*)
            FROM venue_bookings
            WHERE venue_id = ?
            AND booking_date = ?
            AND status IN ('PENDING', 'APPROVED')
            AND start_time < ?
            AND end_time > ?
        """;

        try (Connection con = Database.connect()) {

            // CHECK BOOKING CONFLICTS
            try (PreparedStatement check =
                    con.prepareStatement(conflictSql)) {

                check.setInt(1, venueId);
                check.setString(2, date);
                check.setString(3, endTime);
                check.setString(4, startTime);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }

            // SAVE BOOKING REQUEST
            String insertSql = """
                INSERT INTO venue_bookings (
                    venue_id,
                    event_id,
                    organizer_id,
                    booking_date,
                    start_time,
                    end_time,
                    status
                )
                VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
            """;

            try (PreparedStatement ps =
                    con.prepareStatement(insertSql)) {

                ps.setInt(1, venueId);
                ps.setInt(2, eventId);
                ps.setInt(3, organizerId);
                ps.setString(4, date);
                ps.setString(5, startTime);
                ps.setString(6, endTime);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // GET ORGANIZER BOOKINGS
    public static List<VenueBooking> getBookingsByOrganizer(
            int organizerId) {

        List<VenueBooking> bookings = new ArrayList<>();

        String sql = """
            SELECT
                b.id,
                v.name AS venue_name,
                e.title AS event_title,
                b.booking_date,
                b.start_time,
                b.end_time,
                b.status
            FROM venue_bookings b
            JOIN venues v ON b.venue_id = v.id
            JOIN events e ON b.event_id = e.id
            WHERE b.organizer_id = ?
            ORDER BY b.booking_date DESC
        """;

        try (
            Connection con = Database.connect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, organizerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    bookings.add(new VenueBooking(
                        rs.getInt("id"),
                        rs.getString("venue_name"),
                        rs.getString("event_title"),
                        rs.getString("booking_date"),
                        rs.getString("start_time"),
                        rs.getString("end_time"),
                        rs.getString("status")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }
}
