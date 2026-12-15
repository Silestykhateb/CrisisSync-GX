package client.boundary;

import client.control.EquipmentController;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * <<boundary>> Connection screen: the user types the server IP and port (never hard-coded).
 * It calls only EquipmentController (ECB).
 */
public class ConnectionScreen {

    private static final String DEFAULT_PORT = "5555";   // D7: only a default value, the user can change it

    private final EquipmentController controller;
    private final Consumer<String> onConnected;

    private final TextField hostField = new TextField();
    private final TextField portField = new TextField(DEFAULT_PORT);
    private final Button connectButton = new Button("Connect");
    private final Label messageLabel = new Label();
    private final VBox root;

    public ConnectionScreen(EquipmentController controller, Consumer<String> onConnected) {
        this.controller = controller;
        this.onConnected = onConnected;
        this.root = buildLayout();
    }

    public Parent getView() {
        return root;
    }

    private VBox buildLayout() {
        Label title = new Label("Connect to the CrisisSync server");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        hostField.setPromptText("Server IP, e.g. 192.168.1.10");
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Server IP:"), hostField);
        form.addRow(1, new Label("Port:"), portField);

        connectButton.setDefaultButton(true);           // Enter = Connect
        connectButton.setOnAction(event -> onConnect());

        messageLabel.setWrapText(true);                  // long error reasons wrap to a second line
        VBox box = new VBox(14, title, form, connectButton, messageLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(20));
        return box;
    }

    private void onConnect() {
        String host = clean(hostField.getText());
        if (host.isEmpty()) {
            showMessage("Enter the server IP address.", "red");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(clean(portField.getText()));
        } catch (NumberFormatException e) {
            showMessage("Port must be a whole number.", "red");
            return;
        }
        if (port < 1 || port > 65535) {
            showMessage("Port must be between 1 and 65535.", "red");
            return;
        }

        connectButton.setDisable(true);
        showMessage("Connecting to " + host + ":" + port + " ...", "black");

        // Connecting can take a few seconds, so it runs on a background thread and the window stays responsive.
        Thread worker = new Thread(() -> {
            try {
                controller.connect(host, port);
                Platform.runLater(() -> onConnected.accept(host + ":" + port));
            } catch (Exception e) {
                String reason = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                Platform.runLater(() -> {
                    connectButton.setDisable(false);
                    showMessage("Server unreachable - check the IP and port (" + reason + ").", "red");
                });
            }
        }, "connect-thread");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Removes what is not part of an address: spaces and invisible Unicode format characters
     * (direction marks such as U+200F, U+200E, and U+FEFF) that come with text copied from a chat.
     */
    private static String clean(String text) {
        return text.replaceAll("[\\p{Cf}\\p{Z}\\s]", "");
    }

    private void showMessage(String text, String color) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
    }
}