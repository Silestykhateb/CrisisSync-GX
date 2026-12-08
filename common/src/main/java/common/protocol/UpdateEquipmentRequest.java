package common.protocol;

import common.entity.EquipmentStatus;

import java.io.Serializable;

/**
 * Payload of UPDATE_EQUIPMENT: the client asks to change the status and the station of one item.
 */
public class UpdateEquipmentRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int equipmentId;
    private final EquipmentStatus newStatus;
    private final int newStationId;
    private final int expectedVersion; // the version the client saw (decision D1, option A)

    public UpdateEquipmentRequest(int equipmentId, EquipmentStatus newStatus, int newStationId, int expectedVersion) {
        this.equipmentId = equipmentId;
        this.newStatus = newStatus;
        this.newStationId = newStationId;
        this.expectedVersion = expectedVersion;
    }

    public int getEquipmentId() { return equipmentId; }
    public EquipmentStatus getNewStatus() { return newStatus; }
    public int getNewStationId() { return newStationId; }
    public int getExpectedVersion() { return expectedVersion; }

    @Override
    public String toString() {
        return "item=" + equipmentId + " -> " + newStatus + " station=" + newStationId
                + " expectedVersion=" + expectedVersion;
    }
}
