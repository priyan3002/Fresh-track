package freshtrack.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static final String URL =
            "jdbc:mysql://localhost:3306/freshtrack_db?allowPublicKeyRetrieval=true";
    private static final Properties CONFIG = loadConfig();

    private Database() { }

    private static Properties loadConfig() {
        Properties props = new Properties();
        Path file = Paths.get("db.properties");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
            } catch (IOException e) {
                System.out.println("Could not read db.properties: " + e.getMessage());
            }
        } else {
            System.out.println("db.properties not found. Create it with your MySQL user and password.");
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,
                CONFIG.getProperty("user", "root"),
                CONFIG.getProperty("password", ""));
    }
}