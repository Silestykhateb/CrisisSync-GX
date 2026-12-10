
package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentType;
import common.entity.EquipmentStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAOImpl extends EquipmentDAO {

    @Override
    public List<Equipment> findAll() throws SQLException {

        String sql =
                "SELECT * FROM Equipment ORDER BY equipment_id";

        List<Equipment> equipment = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                equipment.add(mapEquipment(rs));
            }
        }

        return equipment;
    }

    @Override
    public List<Equipment> findByFilter(
            EquipmentType type,
            EquipmentStatus status) throws SQLException {

        String sql = """
                SELECT * FROM Equipment
                WHERE (? IS NULL OR equipment_type = ?)
                  AND (? IS NULL OR status = ?)
                ORDER BY equipment_id
                """;

        String typeValue =
                (type == null) ? null : type.name();

        String statusValue =
                (status == null) ? null : status.name();

        List<Equipment> equipment = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, typeValue);
            stmt.setString(2, typeValue);
            stmt.setString(3, statusValue);
            stmt.setString(4, statusValue);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    equipment.add(mapEquipment(rs));
                }
            }
        }

        return equipment;
    }

    @Override
    public boolean updateStatus(
            int equipmentId,
            EquipmentStatus newStatus,
            int newStationId,
            int expectedVersion) throws SQLException {

        String reserveSql = """
                UPDATE Equipment
                SET status = ?,
                    current_station_id = ?,
                    last_status_update = NOW(),
                    version = version + 1
                WHERE equipment_id = ?
                  AND status = 'Available'
                  AND version = ?
                """;

        String otherUpdateSql = """
                UPDATE Equipment
                SET status = ?,
                    current_station_id = ?,
                    last_status_update = NOW(),
                    version = version + 1
                WHERE equipment_id = ?
                  AND version = ?
                """;

        String sql = (newStatus == EquipmentStatus.Reserved)
                ? reserveSql
                : otherUpdateSql;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus.name());
            stmt.setInt(2, newStationId);
            stmt.setInt(3, equipmentId);
            stmt.setInt(4, expectedVersion);

            return stmt.executeUpdate() == 1;
        }
    }

    private Equipment mapEquipment(ResultSet rs)
            throws SQLException {

        return new Equipment(
                rs.getInt("equipment_id"),
                EquipmentType.valueOf(
                        rs.getString("equipment_type")),
                EquipmentStatus.valueOf(
                        rs.getString("status")),
                rs.getInt("current_station_id"),
                rs.getInt("engine_hours"),
                rs.getTimestamp("last_status_update")
                        .toLocalDateTime(),
                rs.getInt("version")
        );
    }
}
