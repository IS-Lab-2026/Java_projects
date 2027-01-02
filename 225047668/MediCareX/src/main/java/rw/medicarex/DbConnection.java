
package rw.medicarex;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConnection {

    private DbConnection() {}

    private static final String URL =
        "jdbc:mysql://localhost:3306/medicare_db";

    private static final String USER = "medicare_user";

    private static final String PASSWORD = "MediCareLocal#2026";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }
}
