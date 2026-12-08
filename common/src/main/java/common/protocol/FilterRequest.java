package common.protocol;

import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.io.Serializable;

/**
 * Payload of FILTER_EQUIPMENT. A null field means "no filter on this field".
 */
public class FilterRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final EquipmentType type;     // null = any type
    private final EquipmentStatus status; // null = any status

    public FilterRequest(EquipmentType type, EquipmentStatus status) {
        this.type = type;
        this.status = status;
    }

    public EquipmentType getType() { return type; }
    public EquipmentStatus getStatus() { return status; }

    @Override
    public String toString() {
        return "type=" + (type == null ? "any" : type) + " status=" + (status == null ? "any" : status);
    }
}
