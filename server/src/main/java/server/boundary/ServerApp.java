package server.boundary;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import server.control.EquipmentService;
import server.control.ServerEventListener;

/**
 * The server program: one central JavaFX window with the server monitor (S2.5).
 * Main class of G15_Prototype_Server.jar (S2.9).
 */
public class ServerApp extends Application {

    private ServerMonitorScreen monitor;

    @Override
    public void start(Stage stage) {
        monitor = new ServerMonitorScreen(this::createService);
        stage.setTitle("CrisisSync Server Monitor - Group 15");
        stage.setScene(new Scene(monitor.getRoot(), 920, 660));
        stage.show();
    }

    /** Closing the window stops the server and disconnects the clients. */
    @Override
    public void stop() {
        if (monitor != null) {
            monitor.shutdown();
        }
    }

    /**
     * Builds the EquipmentService that reports to the given listener (the monitor screen).
     * The DAO is chosen inside server.control, so this <<boundary>> class never sees the data layer.
     * Until Student 1's EquipmentDAOImpl is in the repository, run FakeServerApp (server/src/test), which
     * builds the service on FakeEquipmentDAO. On integration (S2.9) this becomes: return new EquipmentService(events);
     */
    protected EquipmentService createService(ServerEventListener events) {
        throw new IllegalStateException(
                "EquipmentDAOImpl is not in the project yet - run server.boundary.FakeServerApp (test folder)");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
