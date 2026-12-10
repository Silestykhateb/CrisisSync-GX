package client.boundary;

import client.control.EquipmentController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point of the CrisisSync client (main class of G15_Prototype_Client.jar).
 * Shows the connection screen first, then the equipment screen.
 */
public class ClientApp extends Application {

    private final EquipmentController controller = new EquipmentController();
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("CrisisSync Client");
        showConnectionScreen();
        stage.show();
    }

    private void showConnectionScreen() {
        ConnectionScreen screen = new ConnectionScreen(controller, this::showEquipmentScreen);
        stage.setScene(new Scene(screen.getView(), 440, 260));
    }

    private void showEquipmentScreen(String serverAddress) {
        EquipmentScreen screen = new EquipmentScreen(controller, serverAddress, this::showConnectionScreen);
        stage.setScene(new Scene(screen.getView(), 950, 600));
    }

    @Override
    public void stop() {
        controller.disconnect();                         // close the OCSF connection when the window closes
    }

    public static void main(String[] args) {
        launch(args);
    }
}