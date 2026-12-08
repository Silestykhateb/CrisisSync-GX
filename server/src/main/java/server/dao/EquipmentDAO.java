package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.sql.SQLException;
import java.util.List;

/**
 * Data-access contract for the Equipment table (abstract class, not interface: decision D9).
 * Student 1 writes EquipmentDAOImpl; EquipmentService (Student 2) calls it.
 */
public abstract class EquipmentDAO {

    /** All items, ordered by equipment_id. */
    public abstract List<Equipment> findAll() throws SQLException;

    /** Items matching the filter; a null argument means "no filter on this field". */
    public abstract List<Equipment> findByFilter(EquipmentType type, EquipmentStatus status) throws SQLException;

    /**
     * Optimistic update (decision D1): succeeds only if the item still has expectedVersion.
     * @return true if the row was updated; false = conflict (another client was faster)
     */
    public abstract boolean updateStatus(int equipmentId, EquipmentStatus newStatus,
                                         int newStationId, int expectedVersion) throws SQLException;
}
