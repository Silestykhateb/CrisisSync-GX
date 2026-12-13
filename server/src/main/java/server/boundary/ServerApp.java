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
     * Builds the EquipmentService that reports to the given listener (the monitor screen), on the MySQL DAO.
     * The DAO is chosen inside server.control, so this <<boundary>> class never sees the data layer.
     * MySQL must run on this computer with the database crisissync_proto, and DB_PASSWORD must be set.
     * FakeServerApp (server/src/test) overrides this method to run on FakeEquipmentDAO, without MySQL.
     */
    protected EquipmentService createService(ServerEventListener events) {
        return new EquipmentService(events);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
