package server.control;

import common.entity.Equipment;
import common.protocol.FilterRequest;
import common.protocol.Message;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * OCSF server of CrisisSync (prototype).
 * Receives every request, passes the equipment requests to EquipmentService (it never calls the DAO itself),
 * answers the sender, and after a successful update pushes the new table to all clients (sendToAllClients).
 */
public class CrisisSyncServer extends AbstractServer {

    private static final String INFO_ID = "id";
    private static final String INFO_IP = "ip";
    private static final String INFO_HOST = "host";
    private static final String INFO_GONE = "disconnected";

    private final EquipmentService equipmentService;
    private final ServerEventListener events;
    private final AtomicLong nextClientId = new AtomicLong();

    public CrisisSyncServer(int port, EquipmentService equipmentService, ServerEventListener events) {
        super(port);
        this.equipmentService = equipmentService;
        this.events = events;
    }

    @Override
    protected void serverStarted() {
        events.onLog("Server listening on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        events.onLog("Server stopped listening");
    }

    @Override
    protected void clientConnected(ConnectionToClient client) {
        long id = nextClientId.incrementAndGet();
        String ip = client.getInetAddress().getHostAddress(); // saved now: the socket may be gone later
        client.setInfo(INFO_ID, id);
        client.setInfo(INFO_IP, ip);
        events.onClientConnected(id, ip);
        events.onLog("CONNECTED " + describe(client));
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        markDisconnected(client);
    }

    @Override
    protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
        markDisconnected(client); // a closed window or a dropped network often arrives here (section 8.6 note 3)
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (!(msg instanceof Message message)) {
            events.onLog("IGNORED an unknown object from " + describe(client));
            return;
        }
        String who = describe(client);
        events.onLog("REQUEST " + who + ": " + message);
        try {
            switch (message.getType()) {
                case CLIENT_HELLO -> {
                    client.setInfo(INFO_HOST, message.getPayload());
                    events.onClientHostName(clientId(client), (String) message.getPayload());
                }
                case GET_ALL_EQUIPMENT ->
                        reply(client, new Message(MessageType.EQUIPMENT_LIST, equipmentService.getAllEquipment()));
                case FILTER_EQUIPMENT ->
                        reply(client, new Message(MessageType.EQUIPMENT_LIST,
                                equipmentService.filterEquipment((FilterRequest) message.getPayload())));
                case UPDATE_EQUIPMENT ->
                        handleUpdate((UpdateEquipmentRequest) message.getPayload(), client, who);
                default ->
                        reply(client, new Message(MessageType.ERROR, "Unsupported request: " + message.getType()));
            }
        } catch (SQLException e) {
            events.onLog("DATABASE ERROR for " + who + ": " + e.getMessage());
            reply(client, new Message(MessageType.ERROR, "Database error - please retry"));
        } catch (RuntimeException e) {
            events.onLog("BAD REQUEST from " + who + ": " + e);
            reply(client, new Message(MessageType.ERROR, "Invalid request"));
        }
    }

    /** WRITE: the winner gets UPDATE_SUCCESS and every client gets the new table; the loser gets CONFLICT. */
    private void handleUpdate(UpdateEquipmentRequest request, ConnectionToClient client, String who)
            throws SQLException {
        boolean won = equipmentService.updateEquipment(request, who);
        List<Equipment> table = equipmentService.getAllEquipment();
        if (won) {
            reply(client, new Message(MessageType.UPDATE_SUCCESS, findItem(table, request.getEquipmentId())));
            sendToAllClients(new Message(MessageType.EQUIPMENT_CHANGED, table)); // push only after the update
            events.onLog("BROADCAST EQUIPMENT_CHANGED to " + getNumberOfClients() + " clients");
        } else {
            reply(client, new Message(MessageType.CONFLICT, table)); // the loser sees the current state
        }
    }

    private void reply(ConnectionToClient client, Message message) {
        try {
            client.sendToClient(message);
        } catch (IOException e) {
            events.onLog("SEND FAILED to " + describe(client) + ": " + e.getMessage());
        }
    }

    private void markDisconnected(ConnectionToClient client) {
        if (client.getInfo(INFO_ID) == null || client.getInfo(INFO_GONE) != null) {
            return; // OCSF may call both hooks for one client: report it once
        }
        client.setInfo(INFO_GONE, Boolean.TRUE);
        events.onClientDisconnected(clientId(client));
        events.onLog("DISCONNECTED " + describe(client));
    }

    private static long clientId(ConnectionToClient client) {
        return (Long) client.getInfo(INFO_ID);
    }

    private static String describe(ConnectionToClient client) {
        Object host = client.getInfo(INFO_HOST);
        return "#" + client.getInfo(INFO_ID) + " " + (host == null ? "?" : host)
                + " (" + client.getInfo(INFO_IP) + ")";
    }

    private static Equipment findItem(List<Equipment> table, int equipmentId) {
        for (Equipment e : table) {
            if (e.getEquipmentId() == equipmentId) {
                return e;
            }
        }
        return null;
    }
}
