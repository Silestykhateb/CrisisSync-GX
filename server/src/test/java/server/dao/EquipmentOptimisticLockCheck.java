
package server.dao;

import common.entity.EquipmentStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.ThreadLocalRandom;

public class EquipmentOptimisticLockCheck {

    public static void main(String[] args) throws Exception {

        int testId = ThreadLocalRandom.current()
                .nextInt(900000, 990000);

        boolean inserted = false;

        try {
            // 1. Create a temporary equipment record
            String insertSql = """
                    INSERT INTO Equipment
                    (equipment_id, equipment_type, status,
                     current_station_id, engine_hours,
                     last_status_update, version)
                    VALUES (?, 'Ambulance', 'Available',
                            1, 0, NOW(), 1)
                    """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt =
                         conn.prepareStatement(insertSql)) {

                stmt.setInt(1, testId);
                stmt.executeUpdate();
                inserted = true;
            }

            EquipmentDAO dao = new EquipmentDAOImpl();

            // 2. First reservation should succeed
            boolean first = dao.updateStatus(
                    testId, EquipmentStatus.Reserved, 1, 1);

            System.out.println("First reservation: " + first);

            if (!first) {
                throw new AssertionError(
                        "First reservation should succeed");
            }

            // 3. Stale-version update should fail
            boolean stale = dao.updateStatus(
                    testId, EquipmentStatus.Available, 1, 1);

            System.out.println("Stale update: " + stale);

            if (stale) {
                throw new AssertionError(
                        "Stale version must be rejected");
            }

            // 4. Verify status and updated version
            String selectSql = """
                    SELECT status, version
                    FROM Equipment
                    WHERE equipment_id = ?
                    """;

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt =
                         conn.prepareStatement(selectSql)) {

                stmt.setInt(1, testId);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (!rs.next()) {
                        throw new AssertionError(
                                "Temporary equipment not found");
                    }

                    String status = rs.getString("status");
                    int version = rs.getInt("version");

                    System.out.println("Final status: " + status);
                    System.out.println("Final version: " + version);

                    if (!"Reserved".equals(status)
                            || version != 2) {
                        throw new AssertionError(
                                "Unexpected database state");
                    }
                }
            }

            System.out.println(
                    "OPTIMISTIC LOCKING TEST PASSED");

        } finally {

            // 5. Remove only the temporary record
            if (inserted) {

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt =
                             conn.prepareStatement(
                                     "DELETE FROM Equipment WHERE equipment_id = ?")) {

                    stmt.setInt(1, testId);
                    stmt.executeUpdate();
                }

                System.out.println(
                        "Temporary test record removed");
            }
        }
    }
}
