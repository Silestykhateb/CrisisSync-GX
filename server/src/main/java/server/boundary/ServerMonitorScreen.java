package server.boundary;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import server.control.CrisisSyncServer;
import server.control.EquipmentService;
import server.control.ServerEventListener;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Server JavaFX monitor (S2.5, section 8.3.4): a live table of the clients (IP, host name, status),
 * the concurrency and audit log, and Start / Stop with the port.
 * Receives the server events as a ServerEventListener (Observer pattern). The server calls these methods
 * on OCSF threads, so every screen change goes through Platform.runLater(...) (section 8.6 note 2).
 * The screen knows only <<control>> classes: it gets a recipe that builds the EquipmentService, and never sees
 * the DAO (section 8.2.2: boundary classes never talk to the data layer).
 */
public class ServerMonitorScreen extends ServerEventListener {

    public static final int DEFAULT_PORT = 5555; // decision D7

    private static final String CONNECTED = "CONNECTED";
    private static final String DISCONNECTED = "DISCONNECTED";
    private static final int MAX_LOG_LINES = 2000;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final String GREEN = "-fx-text-fill: #1b7f2a; -fx-font-weight: bold;";
    private static final String RED = "-fx-text-fill: #c62828; -fx-font-weight: bold;";
    private static final String BLUE = "-fx-text-fill: #1565c0;";
    private static final String ORANGE = "-fx-text-fill: #b26a00;";

    private final Function<ServerEventListener, EquipmentService> serviceFactory; // builds the service for this screen
    private CrisisSyncServer server; // null while stopped
    private volatile boolean closing; // true once the window is closing: no more screen updates

    // Screen state: used only on the JavaFX thread
    private final ObservableList<ClientRow> clientRows = FXCollections.observableArrayList();
    private final Map<Long, ClientRow> rowsById = new HashMap<>();
    private final VBox logLines = new VBox(2); // one Label per log line, oldest at the top

    private final TextField portField = new TextField(String.valueOf(DEFAULT_PORT));
    private final Button startButton = new Button("Start");
    private final Button stopButton = new Button("Stop");
    private final Label serverStatusLabel = new Label();
    private final Label connectedCountLabel = new Label();
    private final TableView<ClientRow> clientsTable = new TableView<>(clientRows);
    private final ScrollPane logScroll = new ScrollPane(logLines);
    private final BorderPane root = new BorderPane();

    public ServerMonitorScreen(Function<ServerEventListener, EquipmentService> serviceFactory) {
        this.serviceFactory = serviceFactory;
        buildLayout();
        showStopped();
        refreshConnectedCount();
    }

    /** The window content; ServerApp puts it in the Scene. */
    public Parent getRoot() {
        return root;
    }

    // ---------- Server events (called on OCSF threads) ----------

    @Override
    public void onClientConnected(long clientId, String ip) {
        if (closing) {
            return;
        }
        Platform.runLater(() -> {
            ClientRow row = new ClientRow(clientId, ip);
            rowsById.put(clientId, row);
            clientRows.add(row);
            refreshConnectedCount();
        });
    }

    @Override
    public void onClientHostName(long clientId, String hostName) {
        if (closing) {
            return;
        }
        Platform.runLater(() -> {
            ClientRow row = rowsById.get(clientId);
            if (row != null) {
                row.hostName.set(hostName);
            }
        });
    }

    @Override
    public void onClientDisconnected(long clientId) {
        if (closing) {
            return;
        }
        Platform.runLater(() -> {
            ClientRow row = rowsById.get(clientId);
            if (row != null) {
                row.markDisconnected();
            }
            refreshConnectedCount();
        });
    }

    @Override
    public void onLog(String line) {
        if (closing) {
            return;
        }
        String stampedLine = LocalTime.now().format(TIME) + "  " + line; // time of the event, not of the drawing
        Platform.runLater(() -> addLogLine(stampedLine));
    }

    // ---------- Start / Stop (JavaFX thread) ----------

    private void startServer() {
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
            if (port < 1 || port > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            showError("The port must be a number between 1 and 65535.");
            return;
        }
        clearClients(); // a new run numbers its clients from #1 again
        EquipmentService service;
        try {
            service = serviceFactory.apply(this); // ServerApp: the MySQL DAO; FakeServerApp: the in-memory test DAO
            service.getAllEquipment();            // checks the database before any client connects (logs the SELECT)
        } catch (Exception e) {                   // e.g. MySQL is not running, or DB_PASSWORD is not set
            onLog("START FAILED: " + e.getMessage());
            showError("Could not start the server: the database is not ready.\n" + e.getMessage()
                    + "\nIs MySQL running, does crisissync_proto exist, and is DB_PASSWORD set?");
            return;
        }
        CrisisSyncServer newServer = new CrisisSyncServer(port, service, this);
        try {
            newServer.listen();
        } catch (IOException e) {
            onLog("START FAILED on port " + port + ": " + e.getMessage());
            showError("Could not start the server on port " + port + ".\n" + e.getMessage()
                    + "\nIs another server already running on this port?");
            return;
        }
        server = newServer;
        showRunning(port);
    }

    private void stopServer() {
        if (server == null) {
            return;
        }
        onLog("STOP pressed - closing the server and disconnecting all clients");
        try {
            server.close(); // stops listening and closes every client connection
        } catch (IOException e) {
            onLog("STOP ERROR: " + e.getMessage());
        }
        server = null;
        for (ClientRow row : clientRows) {
            row.markDisconnected(); // in case OCSF did not report every closed client
        }
        refreshConnectedCount();
        showStopped();
    }

    /**
     * Called by ServerApp when the window closes: closes the server and disconnects the clients.
     * The screen is not updated any more - JavaFX is shutting down, and a late update from an OCSF thread
     * would only print errors.
     */
    public void shutdown() {
        closing = true;
        if (server != null) {
            try {
                server.close();
            } catch (IOException e) {
                // the program is ending anyway
            }
            server = null;
        }
    }

    // ---------- Screen helpers (JavaFX thread) ----------

    private void addLogLine(String line) {
        Label lineLabel = new Label(line);
        lineLabel.setStyle(logLineStyle(line));
        logLines.getChildren().add(lineLabel);
        if (logLines.getChildren().size() > MAX_LOG_LINES) {
            logLines.getChildren().remove(0);
        }
    }

    private void clearClients() {
        clientRows.clear();
        rowsById.clear();
        refreshConnectedCount();
    }

    private void removeDisconnectedRows() {
        clientRows.removeIf(row -> DISCONNECTED.equals(row.status.get()));
        rowsById.values().removeIf(row -> DISCONNECTED.equals(row.status.get()));
        refreshConnectedCount();
    }

    private void refreshConnectedCount() {
        long connected = clientRows.stream().filter(row -> CONNECTED.equals(row.status.get())).count();
        connectedCountLabel.setText("Connected: " + connected);
    }

    private void showRunning(int port) {
        serverStatusLabel.setText("Running on port " + port);
        serverStatusLabel.setStyle(GREEN);
        portField.setDisable(true);
        startButton.setDisable(true);
        stopButton.setDisable(false);
    }

    private void showStopped() {
        serverStatusLabel.setText("Stopped");
        serverStatusLabel.setStyle(RED);
        portField.setDisable(false);
        startButton.setDisable(false);
        stopButton.setDisable(true);
    }

    private void showError(String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR, text);
        alert.setHeaderText("Server monitor");
        alert.showAndWait();
    }

    // ---------- Layout ----------

    private void buildLayout() {
        Label title = new Label("CrisisSync Server Monitor");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        portField.setPrefColumnCount(6);
        startButton.setOnAction(event -> startServer());
        stopButton.setOnAction(event -> stopServer());
        HBox controls = new HBox(8, new Label("Port:"), portField, startButton, stopButton, serverStatusLabel);
        controls.setAlignment(Pos.CENTER_LEFT);

        Label addressLabel = new Label("This computer's IP address (type it on the client's connection screen): "
                + localAddresses() + "   - clients on this computer can type localhost");

        VBox top = new VBox(6, title, controls, addressLabel);
        top.setPadding(new Insets(10));

        // Connected clients table (section 8.3.4: IP address, Host Name, connection status)
        TableColumn<ClientRow, String> statusColumn = column("Status", 130, row -> row.status);
        statusColumn.setCellFactory(column -> new TableCell<ClientRow, String>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty ? null : value);
                setStyle(empty || value == null ? "" : (CONNECTED.equals(value) ? GREEN : RED));
            }
        });
        clientsTable.getColumns().add(column("Client", 70, row -> row.clientNumber));
        clientsTable.getColumns().add(column("IP Address", 160, row -> row.ip));
        clientsTable.getColumns().add(column("Host Name", 260, row -> row.hostName));
        clientsTable.getColumns().add(statusColumn);
        clientsTable.getColumns().add(column("Since", 120, row -> row.since));
        clientsTable.setPlaceholder(new Label("No clients yet - press Start, then connect the clients"));

        Button removeDisconnectedButton = new Button("Remove disconnected");
        removeDisconnectedButton.setOnAction(event -> removeDisconnectedRows());
        VBox clientsBox = new VBox(6,
                header("Clients", connectedCountLabel, removeDisconnectedButton), clientsTable);
        clientsBox.setPadding(new Insets(6, 10, 6, 10));
        VBox.setVgrow(clientsTable, Priority.ALWAYS);

        // Concurrency and audit log (section 8.3.4: every request, the winner, the blocked clients)
        logLines.setStyle("-fx-font-family: 'Menlo', 'Consolas', monospace; -fx-font-size: 12px;");
        logLines.setPadding(new Insets(4, 8, 4, 8));
        logScroll.setStyle("-fx-background: white;");
        // Whenever a line is added the lines grow taller: scroll to the bottom, so the newest line is in view
        logLines.heightProperty().addListener((observable, oldHeight, newHeight) ->
                logScroll.setVvalue(logScroll.getVmax()));
        Button clearLogButton = new Button("Clear log");
        clearLogButton.setOnAction(event -> logLines.getChildren().clear());
        VBox logBox = new VBox(6, header("Concurrency & audit log", new Label(""), clearLogButton), logScroll);
        logBox.setPadding(new Insets(6, 10, 10, 10));
        VBox.setVgrow(logScroll, Priority.ALWAYS);

        SplitPane split = new SplitPane(clientsBox, logBox);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.38);

        root.setTop(top);
        root.setCenter(split);
    }

    private static HBox header(String text, Label info, Button button) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox box = new HBox(12, label, info, space, button);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private static TableColumn<ClientRow, String> column(String title, double width,
                                                         Function<ClientRow, StringProperty> property) {
        TableColumn<ClientRow, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> property.apply(cell.getValue()));
        return column;
    }

    /** Colours the important log lines: the winner, the blocked clients, the broadcast, problems. */
    private static String logLineStyle(String line) {
        if (line.contains("WINNER")) {
            return GREEN;
        }
        if (line.contains("BLOCKED")) {
            return RED;
        }
        if (line.contains("BROADCAST")) {
            return BLUE;
        }
        if (line.contains("DISCONNECTED") || line.contains("ERROR") || line.contains("FAILED")) {
            return ORANGE;
        }
        return "";
    }

    /** The IPv4 addresses of this computer: what the clients type when they run on other computers. */
    private static String localAddresses() {
        List<String> addresses = new ArrayList<>();
        try {
            for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!network.isUp() || network.isLoopback() || network.isVirtual()) {
                    continue;
                }
                for (InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (address instanceof Inet4Address && !address.isLinkLocalAddress()) {
                        addresses.add(address.getHostAddress());
                    }
                }
            }
        } catch (SocketException e) {
            return "unknown (" + e.getMessage() + ")";
        }
        return addresses.isEmpty() ? "no network found" : String.join(", ", addresses);
    }

    private static String now() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    /** One row of the clients table. JavaFX properties: a change shows on the screen at once. */
    private static class ClientRow {
        private final StringProperty clientNumber;
        private final StringProperty ip;
        private final StringProperty hostName = new SimpleStringProperty("(waiting for CLIENT_HELLO)");
        private final StringProperty status = new SimpleStringProperty(CONNECTED);
        private final StringProperty since = new SimpleStringProperty(now());

        ClientRow(long clientId, String ip) {
            this.clientNumber = new SimpleStringProperty("#" + clientId);
            this.ip = new SimpleStringProperty(ip);
        }

        void markDisconnected() {
            if (CONNECTED.equals(status.get())) { // once only: both OCSF hooks and Stop may report it
                status.set(DISCONNECTED);
                since.set(now());
            }
        }
    }
}
