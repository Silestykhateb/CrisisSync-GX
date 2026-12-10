package server.boundary;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import server.dao.EquipmentDAO;

/**
 * The server program: one central JavaFX window with the server monitor (S2.5).
 * Main class of G15_Prototype_Server.jar (S2.9).
 */
public class ServerApp extends Application {

    private ServerMonitorScreen monitor;

    @Override
    public void start(Stage stage) {
        monitor = new ServerMonitorScreen(createDao());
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
     * The DAO the server works with.
     * Until Student 1's EquipmentDAOImpl is in the repository, run FakeServerApp (server/src/test),
     * which returns FakeEquipmentDAO here. On integration (S2.9) this line becomes: return new EquipmentDAOImpl();
     */
    protected EquipmentDAO createDao() {
        throw new IllegalStateException(
                "EquipmentDAOImpl is not in the project yet - run server.boundary.FakeServerApp (test folder)");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
