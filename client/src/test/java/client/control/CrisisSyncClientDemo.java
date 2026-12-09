package client.control;

import common.protocol.Message;
import common.protocol.MessageType;
import ocsf.server.AbstractServer;
import ocsf.server.ConnectionToClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Test-only demo for S2.2: a throw-away OCSF server on this computer and one CrisisSyncClient.
 * It is in src/test, so it is never part of the client JAR (the real client reads host and port from the screen).
 */
public class CrisisSyncClientDemo {

    public static void main(String[] args) throws Exception {
        int port = 5555;

        AbstractServer demoServer = new AbstractServer(port) {
            @Override
            protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
                System.out.println("[server] received: " + msg);
                if (msg instanceof Message m && m.getType() == MessageType.GET_ALL_EQUIPMENT) {
                    try {
                        client.sendToClient(new Message(MessageType.EQUIPMENT_LIST, new ArrayList<>()));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        };
        demoServer.listen();

        CountDownLatch reply = new CountDownLatch(1);
        CrisisSyncClient client = new CrisisSyncClient("127.0.0.1", port, new ServerMessageListener() {
            @Override
            public void onMessage(Message message) {
                System.out.println("[client] received: " + message);
                reply.countDown();
            }

            @Override
            public void onConnectionLost(String reason) {
                System.out.println("[client] " + reason);
            }
        });

        client.connect();                                              // sends CLIENT_HELLO
        client.send(new Message(MessageType.GET_ALL_EQUIPMENT, null)); // asks for the table

        boolean ok = reply.await(5, TimeUnit.SECONDS);
        System.out.println(ok ? "OK: the client connected and received a reply"
                              : "FAILED: no reply within 5 seconds");

        client.disconnect();
        demoServer.close();
        System.exit(ok ? 0 : 1);
    }
}
