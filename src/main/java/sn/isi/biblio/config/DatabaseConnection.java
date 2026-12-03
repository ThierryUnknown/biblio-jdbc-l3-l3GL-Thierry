package sn.isi.biblio.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConnection() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire db.properties", e);
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("db.url");
        String user = setting("db.user");
        String password = setting("db.password");
        if (url == null || user == null || password == null) {
            throw new IllegalStateException("Configurez db.url, db.user et db.password dans db.properties");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String name) {
        String value = System.getProperty(name);
        if (value == null) value = PROPERTIES.getProperty(name);
        return value;
    }
}
