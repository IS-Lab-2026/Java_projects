
import java.sql.*;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AdminDatabase {

    // CREATE ADMINISTRATOR TABLE
    public static void initialize() {

        String sql = """
            CREATE TABLE IF NOT EXISTS administrators (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """;

        try (
            Connection con = Database.connect();
            Statement st = con.createStatement()
        ) {

            st.execute(sql);

            System.out.println(
                "Administrator database initialized!"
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

    // CHECK WHETHER AN ADMIN EXISTS
    public static boolean hasAdministrator() {

        String sql =
            "SELECT COUNT(*) FROM administrators";

        try (
            Connection con = Database.connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql)
        ) {

            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // REGISTER FIRST ADMINISTRATOR
    public static boolean registerAdmin(
            String name,
            String email,
            String password) {

        if (hasAdministrator()) {
            return false;
        }

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            return false;
        }

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        try {

            String hash = hashPassword(password, salt);

            String encodedSalt =
                Base64.getEncoder().encodeToString(salt);

            String sql = """
                INSERT INTO administrators
                (full_name, email, password_hash, salt)
                VALUES (?, ?, ?, ?)
            """;

            try (
                Connection con = Database.connect();
                PreparedStatement ps =
                    con.prepareStatement(sql)
            ) {

                ps.setString(1, name.trim());
                ps.setString(2, email.trim().toLowerCase());
                ps.setString(3, hash);
                ps.setString(4, encodedSalt);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // ADMINISTRATOR LOGIN
    public static String loginAdmin(
            String email,
            String password) {

        String sql = """
            SELECT full_name, password_hash, salt
            FROM administrators
            WHERE email = ?
        """;

        try (
            Connection con = Database.connect();
            PreparedStatement ps =
                con.prepareStatement(sql)
        ) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    byte[] salt =
                        Base64.getDecoder().decode(
                            rs.getString("salt")
                        );

                    String enteredHash =
                        hashPassword(password, salt);

                    byte[] stored =
                        Base64.getDecoder().decode(
                            rs.getString("password_hash")
                        );

                    byte[] entered =
                        Base64.getDecoder().decode(
                            enteredHash
                        );

                    if (MessageDigest.isEqual(
                            stored, entered)) {

                        return rs.getString("full_name");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return null;
    }
}
