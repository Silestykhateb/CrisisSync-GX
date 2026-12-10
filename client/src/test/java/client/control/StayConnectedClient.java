package client.control;

import common.protocol.Message;
import common.protocol.MessageType;

import java.util.concurrent.CountDownLatch;

/**
 * Test-only client that stays connected until it is stopped (the red square in IntelliJ).
 * Tests the server monitor before the client screens are ready:
 * run it 3 times -> 3 rows CONNECTED; stop one -> DISCONNECTED; run it again -> a new CONNECTED row.
 * Prints every message from the server, for example the EQUIPMENT_CHANGED broadcast.
 * Optional program arguments: host and port (default 127.0.0.1 5555).
 */
public class StayConnectedClient {

    public static void main(String[] args) throws Exception {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 5555;
        CountDownLatch connectionLost = new CountDownLatch(1);
        CrisisSyncClient client = new CrisisSyncClient(host, port, new ServerMessageListener() {
            @Override
            public void onMessage(Message message) {
                System.out.println("<- " + message);
            }

            @Override
            public void onConnectionLost(String reason) {
                System.out.println("Connection lost: " + reason);
                connectionLost.countDown();
            }
        });
        client.connect();
        System.out.println("Connected to " + host + ":" + port + " - stop me with the red square");
        client.send(new Message(MessageType.GET_ALL_EQUIPMENT, null));
        connectionLost.await(); // stay connected until the server closes the connection or the program is stopped
    }
}
