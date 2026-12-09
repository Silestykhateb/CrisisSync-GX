package client.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.Message;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Test-only console client for a RUNNING server (e.g. FakeServerLauncher).
 * Connects, loads the table, then tries to reserve item 101 for station 2 with the version it saw -
 * like one press of the Update button in the real client.
 * Program arguments (optional): host port   (test default: 127.0.0.1 5555).
 */
public class ClientProbe {

    public static void main(String[] args) throws Exception {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        int port = (args.length > 1) ? Integer.parseInt(args[1]) : 5555;

        BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();
        CrisisSyncClient client = new CrisisSyncClient(host, port, new ServerMessageListener() {
            @Override
            public void onMessage(Message message) {
                inbox.add(message);
            }

            @Override
            public void onConnectionLost(String reason) {
                System.out.println("[probe] " + reason);
            }
        });

        client.connect();
        client.send(new Message(MessageType.GET_ALL_EQUIPMENT, null));
        Message list = next(inbox);
        @SuppressWarnings("unchecked")
        List<Equipment> table = (List<Equipment>) list.getPayload();
        System.out.println("[probe] " + list.getType() + ":");
        table.forEach(e -> System.out.println("          " + e));

        Equipment item101 = table.stream().filter(e -> e.getEquipmentId() == 101).findFirst().orElseThrow();
        System.out.println("[probe] Update: reserve 101 for station 2 with the version I saw = " + item101.getVersion());
        client.send(new Message(MessageType.UPDATE_EQUIPMENT,
                new UpdateEquipmentRequest(101, EquipmentStatus.Reserved, 2, item101.getVersion())));

        Message answer = next(inbox);
        System.out.println("[probe] answer: " + answer.getType()
                + (answer.getType() == MessageType.UPDATE_SUCCESS ? " -> " + answer.getPayload() : ""));
        Message more = inbox.poll(1, TimeUnit.SECONDS); // the broadcast, if this probe won
        if (more != null) {
            System.out.println("[probe] then: " + more.getType());
        }

        client.disconnect();
        System.exit(0);
    }

    private static Message next(BlockingQueue<Message> inbox) throws InterruptedException {
        Message m = inbox.poll(5, TimeUnit.SECONDS);
        if (m == null) {
            throw new AssertionError("no answer from the server within 5 seconds");
        }
        return m;
    }
}
