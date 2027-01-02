
package rw.medicarex.config;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConfig {

   public static Connection getConnection()
        throws SQLException {

    return rw.medicarex.DbConnection.getConnection();
}
    }

