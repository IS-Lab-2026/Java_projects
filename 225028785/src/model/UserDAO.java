
package model;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // Register a new user
    public boolean registerUser(String username, String password)
            throws Exception {

        // Generate a unique salt
        String salt = PasswordHasher.generateSalt();

        // Hash the password
        String hash = PasswordHasher.hashPassword(password, salt);

        String sql = "INSERT INTO user " +
                     "(username, password_hash, password_salt) " +
                     "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, hash);
            statement.setString(3, salt);

            statement.executeUpdate();

            return true;
        }
    }

    // Authenticate an existing user
    public boolean loginUser(String username, String password)
            throws Exception {

        String sql = "SELECT password_hash, password_salt " +
                     "FROM user WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    String storedHash =
                            result.getString("password_hash");

                    String storedSalt =
                            result.getString("password_salt");

                    String enteredHash =
                            PasswordHasher.hashPassword(
                                    password, storedSalt
                            );

                    return java.security.MessageDigest.isEqual(
                            java.util.Base64.getDecoder()
                                    .decode(storedHash),
                            java.util.Base64.getDecoder()
                                    .decode(enteredHash)
                    );
                }

                return false;
            }
        }
    }

public int getUserId(String username) throws Exception {

    String sql = "SELECT id FROM user WHERE username = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, username);

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt("id");
            }

            return -1;
        }
    }
}}

