package client.boundary;

import client.control.EquipmentController;
import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Function;

/**
 * <<boundary>> The equipment screen: table, Load / Filter, and Update of one item.
 * It calls only EquipmentController (ECB) and never touches the network.
 */
public class EquipmentScreen {

    private static final String ALL = "All";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final EquipmentController controller;
    private final Runnable reconnectAction;

    private final TableView<Equipment> table = new TableView<>();
    private final ComboBox<String> typeFilter = new ComboBox<>();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Button filterButton = new Button("Filter");
    private final Button loadButton = new Button("Load");
    private final Label selectedLabel = new Label();
    private final ComboBox<EquipmentStatus> statusBox = new ComboBox<>();
    private final TextField stationField = new TextField();
    private final Button updateButton = new Button("Update");
    private final Button reconnectButton = new Button("Reconnect");
    private final Label feedbackLabel = new Label();
    private final VBox root;

    // The row the user selected, exactly as he SAW it (with its version). Decision D1.
    private Equipment selectedItem;

    public EquipmentScreen(EquipmentController controller, String serverAddress, Runnable reconnectAction) {
        this.controller = controller;
        this.reconnectAction = reconnectAction;
        this.root = buildLayout(serverAddress);
        registerHandlers();
        onLoad();                                        // first load of the table
    }

    public Parent getView() {
        return root;
    }

    // ---------- layout ----------

    private VBox buildLayout(String serverAddress) {
        Label title = new Label("CrisisSync - Equipment   (server " + serverAddress + ")");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // filter row
        typeFilter.getItems().add(ALL);
        for (EquipmentType type : EquipmentType.values()) {
            typeFilter.getItems().add(type.name());
        }
        statusFilter.getItems().add(ALL);
        for (EquipmentStatus status : EquipmentStatus.values()) {
            statusFilter.getItems().add(status.name());
        }
        resetFilters();
        filterButton.setOnAction(event -> onFilter());
        loadButton.setOnAction(event -> onLoad());
        HBox filterRow = new HBox(10, new Label("Type:"), typeFilter, new Label("Status:"), statusFilter,
                filterButton, loadButton);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        // table with the 7 columns of the Equipment table
        table.getColumns().add(column("ID", Equipment::getEquipmentId));
        table.getColumns().add(column("Type", Equipment::getEquipmentType));
        table.getColumns().add(column("Status", Equipment::getStatus));
        table.getColumns().add(column("Station", Equipment::getCurrentStationId));
        table.getColumns().add(column("Engine Hours", Equipment::getEngineHours));
        table.getColumns().add(column("Last Status Update", item -> item.getLastStatusUpdate() == null
                ? "" : item.getLastStatusUpdate().format(TIME_FORMAT)));
        table.getColumns().add(column("Version", Equipment::getVersion));
        table.setItems(controller.getEquipment());       // the table shows the controller's list
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {                      // ignore the "no selection" after a refresh
                selectedItem = newValue;
                statusBox.setValue(newValue.getStatus());
                stationField.setText(String.valueOf(newValue.getCurrentStationId()));
                showSelected();
            }
        });
        // N2: every time the table content is replaced, check whether the selected item is now outdated
        controller.getEquipment().addListener((ListChangeListener<Equipment>) change -> showSelected());
        VBox.setVgrow(table, Priority.ALWAYS);

        // update row
        statusBox.getItems().addAll(EquipmentStatus.values());   // exactly Available, Reserved, OutOfService
        statusBox.setPromptText("New status");
        stationField.setPromptText("Station ID");
        stationField.setPrefWidth(90);
        updateButton.setOnAction(event -> onUpdate());
        reconnectButton.setOnAction(event -> reconnectAction.run());
        reconnectButton.setVisible(false);
        reconnectButton.setManaged(false);
        HBox updateRow = new HBox(10, new Label("New status:"), statusBox, new Label("Station:"), stationField,
                updateButton, reconnectButton);
        updateRow.setAlignment(Pos.CENTER_LEFT);

        showSelected();
        VBox box = new VBox(10, title, filterRow, table, selectedLabel, updateRow, feedbackLabel);
        box.setPadding(new Insets(12));
        return box;
    }

    private <T> TableColumn<Equipment, T> column(String title, Function<Equipment, T> value) {
        TableColumn<Equipment, T> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        return column;
    }

    // ---------- what happens when the server answers (already on the JavaFX thread) ----------

    private void registerHandlers() {
        controller.setSuccessHandler(text -> {
            clearSelection();
            showMessage(text, "green");
        });
        controller.setConflictHandler(text -> {
            clearSelection();
            showMessage("", "black");
            Alert alert = new Alert(Alert.AlertType.WARNING, text, ButtonType.OK);
            alert.setTitle("Conflict");
            alert.setHeaderText("Conflict Alert");
            alert.getDialogPane().setPrefWidth(600);     // wide enough for the whole message
            alert.show();
        });
        controller.setErrorHandler(text -> showMessage(text, "red"));
        controller.setConnectionLostHandler(text -> {
            showMessage(text, "red");
            setActionsDisabled(true);
            reconnectButton.setVisible(true);
            reconnectButton.setManaged(true);
        });
        controller.setFullTableHandler(this::resetFilters);
    }

    // ---------- button actions ----------

    private void onLoad() {
        try {
            resetFilters();
            controller.loadAll();
        } catch (IOException e) {
            showMessage("Could not reach the server: " + e.getMessage(), "red");
        }
    }

    private void onFilter() {
        EquipmentType type = ALL.equals(typeFilter.getValue()) ? null : EquipmentType.valueOf(typeFilter.getValue());
        EquipmentStatus status = ALL.equals(statusFilter.getValue())
                ? null : EquipmentStatus.valueOf(statusFilter.getValue());
        try {
            controller.filter(type, status);
        } catch (IOException e) {
            showMessage("Could not reach the server: " + e.getMessage(), "red");
        }
    }

    private void onUpdate() {
        if (selectedItem == null) {
            showMessage("Select an item in the table first.", "red");
            return;
        }
        EquipmentStatus newStatus = statusBox.getValue();
        if (newStatus == null) {
            showMessage("Choose a new status.", "red");
            return;
        }
        int newStationId;
        try {
            newStationId = Integer.parseInt(stationField.getText().trim());
        } catch (NumberFormatException e) {
            showMessage("Station must be a whole number.", "red");
            return;
        }
        if (newStationId <= 0) {
            showMessage("Station must be a positive whole number.", "red");
            return;
        }
        try {
            controller.update(selectedItem, newStatus, newStationId);
            showMessage("Update sent for item " + selectedItem.getEquipmentId() + "...", "black");
        } catch (IOException e) {
            showMessage("Could not send the update: " + e.getMessage(), "red");
        }
    }

    // ---------- small helpers ----------

    private void resetFilters() {
        typeFilter.setValue(ALL);
        statusFilter.setValue(ALL);
    }

    private void clearSelection() {
        selectedItem = null;
        table.getSelectionModel().clearSelection();
        showSelected();
    }

    private void showSelected() {
        if (selectedItem == null) {
            selectedLabel.setText("Selected: none");
            selectedLabel.setStyle("");
            return;
        }
        String text = "Selected: item " + selectedItem.getEquipmentId()
                + " (" + selectedItem.getStatus() + ", version " + selectedItem.getVersion() + ")";
        Equipment current = findInTable(selectedItem.getEquipmentId());
        if (current != null && current.getVersion() > selectedItem.getVersion()) {
            // The update will still send the version the user SAW; the server will answer CONFLICT (D1).
            selectedLabel.setText(text + " - the table has changed since you selected it");
            selectedLabel.setStyle("-fx-text-fill: darkorange; -fx-font-weight: bold;");
        } else {
            selectedLabel.setText(text);
            selectedLabel.setStyle("");
        }
    }

    private Equipment findInTable(Object equipmentId) {
        for (Equipment item : controller.getEquipment()) {
            if (Objects.equals(item.getEquipmentId(), equipmentId)) {
                return item;
            }
        }
        return null;
    }

    private void showMessage(String text, String color) {
        feedbackLabel.setText(text);
        feedbackLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
    }

    private void setActionsDisabled(boolean disabled) {
        updateButton.setDisable(disabled);
        loadButton.setDisable(disabled);
        filterButton.setDisable(disabled);
    }
}