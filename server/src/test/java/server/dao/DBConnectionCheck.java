
package server.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBConnectionCheck {

    public static void main(String[] args) {

        String sql = "SELECT equipment_id, equipment_type, " +
                "status, current_station_id, engine_hours, version " +
                "FROM Equipment ORDER BY equipment_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            System.out.println("Connected to MySQL successfully!");

            int count = 0;

            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("equipment_id") +
                                " | Type: " + rs.getString("equipment_type") +
                                " | Status: " + rs.getString("status") +
                                " | Version: " + rs.getInt("version")
                );
                count++;
            }

            System.out.println("Total equipment: " + count);

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
