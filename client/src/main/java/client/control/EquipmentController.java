package client.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;
import common.protocol.FilterRequest;
import common.protocol.Message;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * <<control>> Client-side controller of the equipment screens.
 * The screens (<<boundary>>) call only this class; this class talks to CrisisSyncClient.
 * Messages from the server arrive on the OCSF thread and are moved to the JavaFX thread
 * with Platform.runLater(...).
 */
public class EquipmentController extends ServerMessageListener {

    private CrisisSyncClient client;

    // The table content. The EquipmentScreen TableView shows this list directly.
    private final ObservableList<Equipment> equipment = FXCollections.observableArrayList();

    // What the screen wants to happen for each kind of feedback (set by the screen).
    private Consumer<String> successHandler = text -> { };
    private Consumer<String> conflictHandler = text -> { };
    private Consumer<String> errorHandler = text -> { };
    private Consumer<String> connectionLostHandler = text -> { };
    private Runnable fullTableHandler = () -> { };

    // ---------- requests from the screens to the server ----------

    public void connect(String host, int port) throws IOException {
        client = new CrisisSyncClient(host, port, this);
        client.connect();                                    // also sends CLIENT_HELLO
    }

    public void loadAll() throws IOException {
        client.send(new Message(MessageType.GET_ALL_EQUIPMENT, null));
    }

    public void filter(EquipmentType type, EquipmentStatus status) throws IOException {
        client.send(new Message(MessageType.FILTER_EQUIPMENT, new FilterRequest(type, status)));
    }

    public void update(Equipment selected, EquipmentStatus newStatus, int newStationId) throws IOException {
        client.send(new Message(MessageType.UPDATE_EQUIPMENT,
                new UpdateEquipmentRequest(selected.getEquipmentId(), newStatus, newStationId,
                        selected.getVersion())));            // the version the user SAW (decision D1)
    }

    public void disconnect() {
        if (client != null) {
            try {
                client.disconnect();
            } catch (Exception ignored) {
                // the window is closing anyway
            }
        }
    }

    // ---------- messages from the server (OCSF thread) ----------

    @Override
    @SuppressWarnings("unchecked")
    public void onMessage(Message message) {
        Platform.runLater(() -> {                            // from here on: JavaFX thread
            switch (message.getType()) {
                case EQUIPMENT_LIST -> equipment.setAll((List<Equipment>) message.getPayload());
                case EQUIPMENT_CHANGED -> {
                    equipment.setAll((List<Equipment>) message.getPayload());
                    fullTableHandler.run();
                }
                case UPDATE_SUCCESS -> {
                    Equipment updated = (Equipment) message.getPayload();
                    successHandler.accept("Item " + updated.getEquipmentId() + " updated: "
                            + updated.getStatus() + ", station " + updated.getCurrentStationId());
                }
                case CONFLICT -> {
                    equipment.setAll((List<Equipment>) message.getPayload());
                    fullTableHandler.run();
                    conflictHandler.accept(
                            "Conflict: another station updated this item first. The table was refreshed.");
                }
                case ERROR -> errorHandler.accept((String) message.getPayload());
                default -> { }
            }
        });
    }

    @Override
    public void onConnectionLost(String reason) {
        Platform.runLater(() -> connectionLostHandler.accept("Disconnected from the server: " + reason));
    }

    // ---------- used by the screens ----------

    public ObservableList<Equipment> getEquipment() {
        return equipment;
    }

    public void setSuccessHandler(Consumer<String> handler) {
        successHandler = handler;
    }

    public void setConflictHandler(Consumer<String> handler) {
        conflictHandler = handler;
    }

    public void setErrorHandler(Consumer<String> handler) {
        errorHandler = handler;
    }

    public void setConnectionLostHandler(Consumer<String> handler) {
        connectionLostHandler = handler;
    }

    public void setFullTableHandler(Runnable handler) {
        fullTableHandler = handler;
    }
}