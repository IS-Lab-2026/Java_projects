package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class DBConnection {
public static Connection getConnection() throws Exception {

        Path configPath = Path.of(
            System.getProperty("user.home"),
            ".crux",
            "db.properties"
        );

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        }

        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");
        System.out.println("Database URL: " + url);
System.out.println("Database user: " + user);
System.out.println("Password loaded: " + password);
System.out.println("Password length: " +
    (password == null ? 0 : password.length()));

        return DriverManager.getConnection(url, user, password);
    }
}
