package Hotel.Management.System;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

final class Database {
    private Database() {}

    static Connection open() throws SQLException {
        String url = System.getenv("HMS_DB_URL");
        String user = System.getenv("HMS_DB_USER");
        String password = System.getenv("HMS_DB_PASSWORD");
        if (url == null || !url.startsWith("jdbc:mysql:") || user == null || user.isBlank()
                || password == null || password.isEmpty()) {
            throw new SQLException("MySQL connection is not configured.");
        }
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("connectTimeout", "4000");
        properties.setProperty("socketTimeout", "8000");
        return DriverManager.getConnection(url, properties);
    }
}
