
package rw.medicarex;
import rw.medicarex.DbConnection;
import rw.medicarex.config.DatabaseConfig;
import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection =
                 DatabaseConfig.getConnection()) {

            System.out.println(
                "MediCare database connected successfully!"
            );

        } catch (Exception e) {

            System.out.println(
                "Database connection failed!"
            );

            e.printStackTrace();
        }
    }
}

