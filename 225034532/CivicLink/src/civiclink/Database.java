
package civiclink;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL = "jdbc:sqlite:civiclink.db";

    public static Connection connect() throws Exception {
        return DriverManager.getConnection(URL);
    }

    public static void initialize() throws Exception {
        String sql = "CREATE TABLE IF NOT EXISTS reports ("
                + "report_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "category TEXT NOT NULL,"
                + "location TEXT NOT NULL,"
                + "description TEXT NOT NULL,"
                + "priority TEXT NOT NULL,"
                + "status TEXT DEFAULT 'Pending',"
                + "date_reported DATETIME DEFAULT CURRENT_TIMESTAMP"
                + ")";

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public static void saveReport(String category,
            String location, String description,
            String priority) throws Exception {

        String sql = "INSERT INTO reports "
                + "(category, location, description, priority) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, category);
            statement.setString(2, location);
            statement.setString(3, description);
            statement.setString(4, priority);

            statement.executeUpdate();
        }
    }

    public static List<Object[]> getReports() throws Exception {

        List<Object[]> reports = new ArrayList<>();

       String sql = "SELECT report_id, category, location, "
        + "description, priority, status, date_reported "
        + "FROM reports ORDER BY report_id DESC";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                Object[] report = {
    result.getInt("report_id"),
    result.getString("category"),
    result.getString("location"),
    result.getString("description"),
    result.getString("priority"),
    result.getString("status"),
    result.getString("date_reported")
};

                reports.add(report);
            }
        }

        return reports;
    }

    public static void updateStatus(int reportId,
            String status) throws Exception {

        String sql = "UPDATE reports SET status = ? "
                + "WHERE report_id = ?";

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, reportId);

            statement.executeUpdate();
        }
    }
    public static void deleteReport(int reportId) throws Exception {

    String sql = "DELETE FROM reports WHERE report_id = ?";

    try (Connection connection = connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, reportId);
        statement.executeUpdate();
    }
}
}
