package client.control;

import common.protocol.Message;

/**
 * Receives what CrisisSyncClient gets from the server (Observer pattern).
 * Abstract class, not interface (decision D9).
 * Both methods are called on the OCSF thread: a JavaFX subclass must update
 * the screen only inside Platform.runLater(...).
 */
public abstract class ServerMessageListener {

    /** A message arrived from the server. */
    public abstract void onMessage(Message message);

    /** The connection to the server was lost (not closed on purpose). */
    public abstract void onConnectionLost(String reason);
}
