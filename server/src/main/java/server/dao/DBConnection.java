
package server.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/crisissync_proto";

    private DBConnection() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {

        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || username.isBlank()) {
            username = "root";
        }

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "DB_PASSWORD environment variable is not configured");
        }

        return DriverManager.getConnection(URL, username, password);
    }
}
