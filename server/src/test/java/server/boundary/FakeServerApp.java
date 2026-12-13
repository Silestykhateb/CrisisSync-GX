package server.boundary;

import server.control.EquipmentService;
import server.control.ServerEventListener;
import server.dao.FakeEquipmentDAO;

/**
 * Test-only: the real server program (ServerApp and its monitor screen) with FakeEquipmentDAO instead of MySQL.
 * Used until Student 1's EquipmentDAOImpl is in the repository; after that, run ServerApp itself.
 */
public class FakeServerApp extends ServerApp {

    @Override
    protected EquipmentService createService(ServerEventListener events) {
        return new EquipmentService(new FakeEquipmentDAO(), events);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
