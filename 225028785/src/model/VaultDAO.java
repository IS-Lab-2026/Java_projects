
package model;

import database.DBConnection;
import java.sql.*;

public class VaultDAO {

public java.util.List<String> listCredentials(int userId)
        throws Exception {

    java.util.List<String> credentials =
            new java.util.ArrayList<>();

    String sql = """
            SELECT id, web_name
            FROM vault
            WHERE user_id = ?
            ORDER BY id
            """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, userId);

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                int id = result.getInt("id");
                String webName = result.getString("web_name");

                credentials.add(id + ". " + webName);
            }
        }
    }

    return credentials;
}


    public boolean saveCredential(
            int userId,
            String webName,
            String encryptedPassword,
            String salt,
            String iv
    ) throws Exception {

        String sql = """
                INSERT INTO vault
                (user_id, web_name, web_passencrypted,
                 web_passsalt, web_passiv)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, webName);
            statement.setString(3, encryptedPassword);
            statement.setString(4, salt);
            statement.setString(5, iv);

            return statement.executeUpdate() > 0;
        }
    }

    public ResultSet getCredentials(int userId)
            throws Exception {

        Connection connection = DBConnection.getConnection();

        String sql = """
                SELECT id, web_name
                FROM vault
                WHERE user_id = ?
                """;

        PreparedStatement statement =
                connection.prepareStatement(sql);

        statement.setInt(1, userId);

        return statement.executeQuery();
    }

public Credential getCredentialById(int userId, int credentialId)
        throws Exception {

    String sql = """
            SELECT id, web_name, web_passencrypted,
                   web_passsalt, web_passiv
            FROM vault
            WHERE user_id = ? AND id = ?
            """;

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, userId);
        statement.setInt(2, credentialId);

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return new Credential(
                        result.getInt("id"),
                        result.getString("web_name"),
                        result.getString("web_passencrypted"),
                        result.getString("web_passsalt"),
                        result.getString("web_passiv")
                );
            }
        }
    }

    return null;
}

}


