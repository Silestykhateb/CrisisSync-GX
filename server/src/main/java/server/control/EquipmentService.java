package server.control;

import common.entity.Equipment;
import common.protocol.FilterRequest;
import common.protocol.UpdateEquipmentRequest;
import server.dao.EquipmentDAO;
import server.dao.EquipmentDAOImpl;

import java.sql.SQLException;
import java.util.List;

/**
 * Equipment operations of the prototype: read the table, filter it, update one item.
 * The only server class that calls the DAO (decision D5); it writes every SQL operation to the server log.
 */
public class EquipmentService {

    private final EquipmentDAO dao;
    private final ServerEventListener events;

    /** The real server: the MySQL DAO of Student 1 (crisissync_proto, password from DB_PASSWORD). */
    public EquipmentService(ServerEventListener events) {
        this(new EquipmentDAOImpl(), events);
    }

    /** Tests and demos: any DAO, for example FakeEquipmentDAO (no MySQL needed). */
    public EquipmentService(EquipmentDAO dao, ServerEventListener events) {
        this.dao = dao;
        this.events = events;
    }

    /** READ: the whole table. */
    public List<Equipment> getAllEquipment() throws SQLException {
        List<Equipment> rows = dao.findAll();
        events.onLog("SELECT * FROM Equipment -> " + rows.size() + " rows");
        return rows;
    }

    /** READ: the table filtered by type and/or status (null = any). */
    public List<Equipment> filterEquipment(FilterRequest filter) throws SQLException {
        List<Equipment> rows = dao.findByFilter(filter.getType(), filter.getStatus());
        events.onLog("SELECT FROM Equipment WHERE " + filter + " -> " + rows.size() + " rows");
        return rows;
    }

    /**
     * WRITE: optimistic update of one item (decision D1).
     * @return true if this client won (1 row updated); false if it was blocked by a conflict (0 rows)
     */
    public boolean updateEquipment(UpdateEquipmentRequest request, String clientName) throws SQLException {
        boolean updated = dao.updateStatus(request.getEquipmentId(), request.getNewStatus(),
                request.getNewStationId(), request.getExpectedVersion());
        if (updated) {
            events.onLog("UPDATE Equipment item " + request.getEquipmentId()
                    + " -> 1 row   WINNER: " + clientName);
        } else {
            events.onLog("UPDATE Equipment item " + request.getEquipmentId()
                    + " -> 0 rows  BLOCKED (conflict): " + clientName);
        }
        return updated;
    }
}
