package server.control;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Test-only ServerEventListener: prints the server events to the console
 * (stands in for the JavaFX server monitor until S2.5 is ready).
 */
public class ConsoleServerEventListener extends ServerEventListener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @Override
    public void onClientConnected(long clientId, String ip) {
        print("[monitor] client #" + clientId + " " + ip + " -> CONNECTED");
    }

    @Override
    public void onClientHostName(long clientId, String hostName) {
        print("[monitor] client #" + clientId + " host name = " + hostName);
    }

    @Override
    public void onClientDisconnected(long clientId) {
        print("[monitor] client #" + clientId + " -> DISCONNECTED");
    }

    @Override
    public void onLog(String line) {
        print("[log] " + line);
    }

    private static synchronized void print(String text) {
        System.out.println(LocalTime.now().format(TIME) + "  " + text);
    }
}
