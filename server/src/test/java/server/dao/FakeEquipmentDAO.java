package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Test-only DAO (S2.4): the 5 seed rows of the Equipment table, kept in memory.
 * Same rules as EquipmentDAOImpl (decision D1, section 8.6 note 1):
 * a reservation needs status Available AND the expected version; any other change needs the expected version;
 * every successful update sets the station, the time, and version + 1.
 * Lets the server run and be tested before the real database layer is connected.
 */
public class FakeEquipmentDAO extends EquipmentDAO {

    private final Map<Integer, Equipment> rows = new TreeMap<>(); // sorted by equipment_id

    public FakeEquipmentDAO() {
        LocalDateTime now = LocalDateTime.now();
        put(new Equipment(101, EquipmentType.Ambulance, EquipmentStatus.Available, 1, 420, now, 1));
        put(new Equipment(102, EquipmentType.FireTruck, EquipmentStatus.Available, 1, 890, now, 1));
        put(new Equipment(103, EquipmentType.Bulldozer, EquipmentStatus.OutOfService, 2, 1540, now, 1));
        put(new Equipment(104, EquipmentType.DecontaminationTent, EquipmentStatus.Available, 3, 110, now, 1));
        put(new Equipment(105, EquipmentType.Generator, EquipmentStatus.Reserved, 2, 630, now, 1));
    }

    private void put(Equipment equipment) {
        rows.put(equipment.getEquipmentId(), equipment);
    }

    @Override
    public synchronized List<Equipment> findAll() {
        return new ArrayList<>(rows.values());
    }

    @Override
    public synchronized List<Equipment> findByFilter(EquipmentType type, EquipmentStatus status) {
        List<Equipment> result = new ArrayList<>();
        for (Equipment e : rows.values()) {
            boolean typeMatches = (type == null) || e.getEquipmentType() == type;
            boolean statusMatches = (status == null) || e.getStatus() == status;
            if (typeMatches && statusMatches) {
                result.add(e);
            }
        }
        return result;
    }

    @Override
    public synchronized boolean updateStatus(int equipmentId, EquipmentStatus newStatus,
                                             int newStationId, int expectedVersion) {
        Equipment current = rows.get(equipmentId);
        if (current == null || current.getVersion() != expectedVersion) {
            return false; // like "WHERE equipment_id = ? AND version = ?" matching 0 rows
        }
        if (newStatus == EquipmentStatus.Reserved && current.getStatus() != EquipmentStatus.Available) {
            return false; // like "AND status = 'Available'" matching 0 rows
        }
        put(new Equipment(equipmentId, current.getEquipmentType(), newStatus, newStationId,
                current.getEngineHours(), LocalDateTime.now(), current.getVersion() + 1));
        return true;
    }
}
