package com.mycompany.clubconnect;

import javax.swing.filechooser.FileSystemView;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Pattern;

public class DataStore {

    public static final Pattern WHATSAPP_PATTERN = Pattern.compile("^\\+[1-9]\\d{7,14}$");
    public static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final String DEFAULT_DB_URL =
            "jdbc:mysql://localhost:3306/clubconnect_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_DB_USER = "root";

    private static final DateTimeFormatter FILE_TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final File configFile;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public DataStore() throws IOException {
        File dataDir = new File(System.getProperty("user.home"), "ClubConnectData");
        if (!dataDir.exists() && !dataDir.mkdirs()) {
            throw new IOException("Unable to create configuration folder: " + dataDir.getAbsolutePath());
        }
        this.configFile = new File(dataDir, "db.properties");
        Properties props = loadOrCreateProperties();

        this.dbUrl = resolveSetting("CLUBCONNECT_DB_URL", props.getProperty("db.url"), DEFAULT_DB_URL);
        this.dbUser = resolveSetting("CLUBCONNECT_DB_USER", props.getProperty("db.user"), DEFAULT_DB_USER);
        this.dbPassword = resolvePassword(props);

        verifyConnection();
    }

    private Properties loadOrCreateProperties() throws IOException {
        Properties props = new Properties();
        if (!configFile.exists()) {
            props.setProperty("db.url", DEFAULT_DB_URL);
            props.setProperty("db.user", DEFAULT_DB_USER);
            props.setProperty("db.password", "");
            try (FileOutputStream fos = new FileOutputStream(configFile)) {
                props.store(fos, "ClubConnect MySQL Database Settings - enter your MySQL password below");
            }
            return props;
        }
        try (FileInputStream fis = new FileInputStream(configFile)) {
            props.load(fis);
        }
        return props;
    }

    private String resolveSetting(String envName, String propValue, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        if (propValue != null && !propValue.trim().isEmpty()) {
            return propValue.trim();
        }
        return fallback;
    }

    private String resolvePassword(Properties props) {
        String env = System.getenv("CLUBCONNECT_DB_PASSWORD");
        if (env != null) {
            return env;
        }
        return props.getProperty("db.password", "");
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    private void verifyConnection() throws IOException {
        try (Connection conn = openConnection()) {
            if (!conn.isValid(5)) {
                throw new IOException("MySQL connection check failed.");
            }
        } catch (SQLException ex) {
            throw new IOException(
                    "Could not connect to MySQL.\n"
                            + "Check your db.url, db.user, and db.password in:\n"
                            + configFile.getAbsolutePath() + "\n\n"
                            + "Details: " + ex.getMessage(),
                    ex
            );
        }
    }

    public String getDataDirectoryPath() {
        int queryIdx = dbUrl.indexOf('?');
        String cleanUrl = queryIdx >= 0 ? dbUrl.substring(0, queryIdx) : dbUrl;
        return cleanUrl.replace("jdbc:mysql://", "");
    }

    public List<Club> getAllClubs() {
        String sql = "SELECT id, name, category, mission, meeting_schedule, leader_password, active "
                + "FROM clubs ORDER BY id ASC";
        List<Club> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClub(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load clubs from MySQL: " + ex.getMessage(), ex);
        }
        return list;
    }

    public List<Club> getActiveClubs() {
        String sql = "SELECT id, name, category, mission, meeting_schedule, leader_password, active "
                + "FROM clubs WHERE active = TRUE ORDER BY name ASC";
        List<Club> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClub(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load active clubs from MySQL: " + ex.getMessage(), ex);
        }
        return list;
    }

    public List<Club> searchActiveClubs(String searchText, String categoryFilter) {
        String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase(Locale.ROOT);
        String normalizedCategory = categoryFilter == null ? "All Categories" : categoryFilter.trim();

        StringBuilder sql = new StringBuilder(
                "SELECT id, name, category, mission, meeting_schedule, leader_password, active "
                        + "FROM clubs WHERE active = TRUE");
        List<String> params = new ArrayList<>();

        if (!"All Categories".equalsIgnoreCase(normalizedCategory)) {
            sql.append(" AND LOWER(category) = LOWER(?)");
            params.add(normalizedCategory);
        }
        if (!normalizedSearch.isEmpty()) {
            sql.append(" AND (LOWER(name) LIKE ? OR LOWER(category) LIKE ? OR LOWER(mission) LIKE ?)");
            String pattern = "%" + normalizedSearch + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY name ASC");

        List<Club> matches = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    matches.add(mapClub(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to search clubs in MySQL: " + ex.getMessage(), ex);
        }
        return matches;
    }

    public List<String> getActiveCategories() {
        String sql = "SELECT DISTINCT category FROM clubs WHERE active = TRUE ORDER BY category ASC";
        List<String> categories = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load categories from MySQL: " + ex.getMessage(), ex);
        }
        return categories;
    }

    public synchronized Club addClub(String name,
                                     String category,
                                     String mission,
                                     String meetingSchedule,
                                     String leaderPassword,
                                     boolean active) throws IOException {
        String cleanName = name == null ? "" : name.trim();
        String cleanCategory = category == null ? "" : category.trim();
        String cleanMission = mission == null ? "" : mission.trim();
        String cleanSchedule = meetingSchedule == null ? "" : meetingSchedule.trim();
        String cleanPassword = leaderPassword == null || leaderPassword.trim().isEmpty()
                ? "admin123"
                : leaderPassword.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Club name is required.");
        }
        if (cleanCategory.isEmpty()) {
            throw new IllegalArgumentException("Club category is required.");
        }
        if (cleanSchedule.isEmpty()) {
            throw new IllegalArgumentException("Meeting schedule is required.");
        }
        if (cleanMission.isEmpty()) {
            throw new IllegalArgumentException("Mission summary is required.");
        }

        try (Connection conn = openConnection()) {
            String checkSql = "SELECT COUNT(*) FROM clubs WHERE LOWER(name) = LOWER(?)";
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, cleanName);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("A club named \"" + cleanName + "\" already exists.");
                    }
                }
            }

            String nextId = generateNextId(conn, "clubs", "CLB-%03d");
            String insertSql = "INSERT INTO clubs (id, name, category, mission, meeting_schedule, leader_password, active) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, nextId);
                insertPs.setString(2, cleanName);
                insertPs.setString(3, cleanCategory);
                insertPs.setString(4, cleanMission);
                insertPs.setString(5, cleanSchedule);
                insertPs.setString(6, cleanPassword);
                insertPs.setBoolean(7, active);
                insertPs.executeUpdate();
            }
            return new Club(nextId, cleanName, cleanCategory, cleanMission, cleanSchedule, cleanPassword, active);
        } catch (SQLException ex) {
            throw new IOException("Failed to save new club to MySQL: " + ex.getMessage(), ex);
        }
    }

    public synchronized Club toggleClubStatus(String clubId) throws IOException {
        try (Connection conn = openConnection()) {
            Club current = findClubById(conn, clubId);
            if (current == null) {
                throw new IllegalArgumentException("Club not found: " + clubId);
            }
            boolean newStatus = !current.isActive();
            String updateSql = "UPDATE clubs SET active = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBoolean(1, newStatus);
                ps.setString(2, clubId);
                ps.executeUpdate();
            }
            current.setActive(newStatus);
            return current;
        } catch (SQLException ex) {
            throw new IOException("Failed to update club status in MySQL: " + ex.getMessage(), ex);
        }
    }

    public synchronized StudentLead submitStudentLead(Club club,
                                                      String fullName,
                                                      String whatsappNumber,
                                                      String universityEmail,
                                                      String academicProgram) throws IOException {
        if (club == null) {
            throw new IllegalArgumentException("Please select an active club from the directory first.");
        }
        if (!club.isActive()) {
            throw new IllegalArgumentException("This club is currently inactive and not accepting registrations.");
        }

        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanWhatsapp = whatsappNumber == null ? "" : whatsappNumber.trim();
        String cleanEmail = universityEmail == null ? "" : universityEmail.trim();
        String cleanProgram = academicProgram == null ? "" : academicProgram.trim();

        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Full Name is required.");
        }
        if (!WHATSAPP_PATTERN.matcher(cleanWhatsapp).matches()) {
            throw new IllegalArgumentException(
                    "Invalid International WhatsApp Number. Use format +[country code][number], e.g. +250788123456 (8 to 15 digits total, no spaces).");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException(
                    "Invalid University Email address. Please enter a valid email such as name@university.edu.");
        }
        if (cleanProgram.isEmpty()) {
            throw new IllegalArgumentException("Academic Program is required.");
        }

        try (Connection conn = openConnection()) {
            String dupEmailSql = "SELECT COUNT(*) FROM student_leads WHERE club_id = ? AND LOWER(university_email) = LOWER(?)";
            try (PreparedStatement ps = conn.prepareStatement(dupEmailSql)) {
                ps.setString(1, club.getId());
                ps.setString(2, cleanEmail);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalArgumentException(
                                "Duplicate registration blocked: Email \"" + cleanEmail + "\" is already registered for " + club.getName() + ".");
                    }
                }
            }

            String dupPhoneSql = "SELECT COUNT(*) FROM student_leads WHERE club_id = ? AND whatsapp_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(dupPhoneSql)) {
                ps.setString(1, club.getId());
                ps.setString(2, cleanWhatsapp);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalArgumentException(
                                "Duplicate registration blocked: WhatsApp number \"" + cleanWhatsapp + "\" is already registered for " + club.getName() + ".");
                    }
                }
            }

            String nextId = generateNextId(conn, "student_leads", "LEAD-%04d");
            StudentLead lead = new StudentLead(
                    nextId,
                    club.getId(),
                    club.getName(),
                    cleanName,
                    cleanWhatsapp,
                    cleanEmail,
                    cleanProgram
            );

            String insertSql = "INSERT INTO student_leads "
                    + "(id, club_id, club_name, full_name, whatsapp_number, university_email, academic_program, submitted_at, onboarded) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, lead.getId());
                ps.setString(2, lead.getClubId());
                ps.setString(3, lead.getClubName());
                ps.setString(4, lead.getFullName());
                ps.setString(5, lead.getWhatsappNumber());
                ps.setString(6, lead.getUniversityEmail());
                ps.setString(7, lead.getAcademicProgram());
                ps.setString(8, lead.getSubmittedAt());
                ps.setBoolean(9, lead.isOnboarded());
                ps.executeUpdate();
            }
            return lead;
        } catch (SQLException ex) {
            throw new IOException("Failed to save student lead to MySQL: " + ex.getMessage(), ex);
        }
    }

    public List<StudentLead> getLeadsForClub(String clubId) {
        List<StudentLead> result = new ArrayList<>();
        if (clubId == null) {
            return result;
        }
        String sql = "SELECT id, club_id, club_name, full_name, whatsapp_number, university_email, "
                + "academic_program, submitted_at, onboarded "
                + "FROM student_leads WHERE club_id = ? ORDER BY id ASC";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapLead(rs));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to load leads from MySQL: " + ex.getMessage(), ex);
        }
        return result;
    }

    public int getLeadCountForClub(String clubId) {
        String sql = "SELECT COUNT(*) FROM student_leads WHERE club_id = ?";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to count leads in MySQL: " + ex.getMessage(), ex);
        }
    }

    public int getTotalLeadCount() {
        return runCountQuery("SELECT COUNT(*) FROM student_leads");
    }

    public int getTotalOnboardedCount() {
        return runCountQuery("SELECT COUNT(*) FROM student_leads WHERE onboarded = TRUE");
    }

    private int runCountQuery(String sql) {
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new RuntimeException("Failed to run count query in MySQL: " + ex.getMessage(), ex);
        }
    }

    public synchronized StudentLead toggleLeadOnboarded(String leadId) throws IOException {
        try (Connection conn = openConnection()) {
            StudentLead lead = findLeadById(conn, leadId);
            if (lead == null) {
                throw new IllegalArgumentException("Student lead not found: " + leadId);
            }
            boolean updatedStatus = !lead.isOnboarded();
            String sql = "UPDATE student_leads SET onboarded = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setBoolean(1, updatedStatus);
                ps.setString(2, leadId);
                ps.executeUpdate();
            }
            lead.setOnboarded(updatedStatus);
            return lead;
        } catch (SQLException ex) {
            throw new IOException("Failed to update onboarded status in MySQL: " + ex.getMessage(), ex);
        }
    }

    public File exportClubLeadsToCsv(Club club) throws IOException {
        if (club == null) {
            throw new IllegalArgumentException("No club selected for export.");
        }
        List<StudentLead> clubLeads = getLeadsForClub(club.getId());
        if (clubLeads.isEmpty()) {
            throw new IllegalStateException("No prospective student leads have registered for " + club.getName() + " yet.");
        }

        File exportDir = resolveDesktopDirectory();
        String safeClubName = club.getName().replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (safeClubName.isEmpty()) {
            safeClubName = "Club";
        }
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP_FORMAT);
        File csvFile = new File(exportDir, "ClubConnect_" + safeClubName + "_Leads_" + timestamp + ".csv");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile), StandardCharsets.UTF_8))) {
            writer.write("Lead ID,Full Name,WhatsApp Number,University Email,Academic Program,Submitted At,Onboarded");
            writer.newLine();
            for (StudentLead lead : clubLeads) {
                writer.write(escapeCsv(lead.getId()));
                writer.write(',');
                writer.write(escapeCsv(lead.getFullName()));
                writer.write(',');
                writer.write(escapeCsv(lead.getWhatsappNumber()));
                writer.write(',');
                writer.write(escapeCsv(lead.getUniversityEmail()));
                writer.write(',');
                writer.write(escapeCsv(lead.getAcademicProgram()));
                writer.write(',');
                writer.write(escapeCsv(lead.getSubmittedAt()));
                writer.write(',');
                writer.write(escapeCsv(lead.isOnboarded() ? "Yes" : "Pending"));
                writer.newLine();
            }
        }
        return csvFile;
    }

    private Club findClubById(Connection conn, String clubId) throws SQLException {
        String sql = "SELECT id, name, category, mission, meeting_schedule, leader_password, active "
                + "FROM clubs WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clubId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapClub(rs) : null;
            }
        }
    }

    private StudentLead findLeadById(Connection conn, String leadId) throws SQLException {
        String sql = "SELECT id, club_id, club_name, full_name, whatsapp_number, university_email, "
                + "academic_program, submitted_at, onboarded "
                + "FROM student_leads WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLead(rs) : null;
            }
        }
    }

    private Club mapClub(ResultSet rs) throws SQLException {
        return new Club(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getString("mission"),
                rs.getString("meeting_schedule"),
                rs.getString("leader_password"),
                rs.getBoolean("active")
        );
    }

    private StudentLead mapLead(ResultSet rs) throws SQLException {
        return new StudentLead(
                rs.getString("id"),
                rs.getString("club_id"),
                rs.getString("club_name"),
                rs.getString("full_name"),
                rs.getString("whatsapp_number"),
                rs.getString("university_email"),
                rs.getString("academic_program"),
                rs.getString("submitted_at"),
                rs.getBoolean("onboarded")
        );
    }

    private File resolveDesktopDirectory() {
        File standardDesktop = new File(System.getProperty("user.home"), "Desktop");
        if (standardDesktop.exists() && standardDesktop.isDirectory()) {
            return standardDesktop;
        }
        File systemHome = FileSystemView.getFileSystemView().getHomeDirectory();
        if (systemHome != null && systemHome.exists() && systemHome.isDirectory()) {
            return systemHome;
        }
        return new File(System.getProperty("user.home"));
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private String generateNextId(Connection conn, String tableName, String format) throws SQLException {
        String sql = "clubs".equals(tableName) ? "SELECT id FROM clubs" : "SELECT id FROM student_leads";
        int maxNum = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                maxNum = Math.max(maxNum, extractTrailingNumber(rs.getString("id")));
            }
        }
        return String.format(format, maxNum + 1);
    }

    private int extractTrailingNumber(String id) {
        if (id == null) {
            return 0;
        }
        int dashIdx = id.lastIndexOf('-');
        if (dashIdx >= 0 && dashIdx + 1 < id.length()) {
            try {
                return Integer.parseInt(id.substring(dashIdx + 1));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }
}