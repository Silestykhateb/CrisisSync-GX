package common.entity;

/**
 * Status of an equipment item (decision D10: prototype spelling).
 * The constants are spelled exactly like the values of Equipment.status in MySQL,
 * so that EquipmentStatus.valueOf(rs.getString("status")) works.
 */
public enum EquipmentStatus {
    Available,
    Reserved,
    OutOfService
}
