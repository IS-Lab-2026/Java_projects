package pharmacy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Properties;

final class Database {
    static Connection open() throws SQLException {
        Properties settings = new Properties();
        try (var reader = Files.newBufferedReader(Path.of("database.properties"))) {
            settings.load(reader);
        } catch (IOException ex) {
            throw new SQLException("Open the project folder containing database.properties.", ex);
        }
        return DriverManager.getConnection(settings.getProperty("url"),
                settings.getProperty("user"), settings.getProperty("password"));
    }
}
