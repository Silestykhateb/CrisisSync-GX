package server.control;

/**
 * Receives what happens on the server (Observer pattern) - e.g. the server monitor screen.
 * Abstract class, not interface (decision D9).
 * The methods are called on OCSF threads: a JavaFX subclass must update the screen only inside Platform.runLater(...).
 */
public abstract class ServerEventListener {

    /** A client connected; clientId is given by the server, ip is the client's IP address. */
    public abstract void onClientConnected(long clientId, String ip);

    /** The client sent its host name (CLIENT_HELLO). */
    public abstract void onClientHostName(long clientId, String hostName);

    /** The client disconnected, or its connection failed. */
    public abstract void onClientDisconnected(long clientId);

    /** One line for the concurrency and audit log. */
    public abstract void onLog(String line);
}
