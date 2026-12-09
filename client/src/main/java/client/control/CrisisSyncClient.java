package client.control;

import common.protocol.Message;
import common.protocol.MessageType;
import ocsf.client.AbstractClient;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * OCSF client of a CrisisSync station.
 * The host and the port come from the connection screen (never hard-coded).
 * Every message from the server is passed to the ServerMessageListener (Observer).
 */
public class CrisisSyncClient extends AbstractClient {

    private final ServerMessageListener listener;
    private volatile boolean closingOnPurpose; // true while disconnect() runs
    private volatile boolean lossReported;     // report a lost connection only once

    public CrisisSyncClient(String host, int port, ServerMessageListener listener) {
        super(host, port);
        this.listener = listener;
    }

    /** Opens the connection and introduces this station to the server (CLIENT_HELLO). */
    public void connect() throws IOException {
        closingOnPurpose = false;
        lossReported = false;
        openConnection();
        send(new Message(MessageType.CLIENT_HELLO, localHostName()));
    }

    /** Sends one request to the server. */
    public void send(Message message) throws IOException {
        sendToServer(message);
    }

    /** Closes the connection on purpose (no "connection lost" report). */
    public void disconnect() throws IOException {
        closingOnPurpose = true;
        closeConnection();
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof Message message) {
            listener.onMessage(message);
        } else {
            System.err.println("Ignored an unknown object from the server: " + msg);
        }
    }

    @Override
    protected void connectionException(Exception exception) {
        reportLoss("Connection to the server was lost: " + exception.getMessage());
    }

    @Override
    protected void connectionClosed() {
        reportLoss("The server closed the connection");
    }

    private synchronized void reportLoss(String reason) {
        if (closingOnPurpose || lossReported) {
            return;
        }
        lossReported = true;
        listener.onConnectionLost(reason);
    }

    private static String localHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown-host";
        }
    }
}
