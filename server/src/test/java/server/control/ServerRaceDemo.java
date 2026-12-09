package server.control;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.protocol.Message;
import common.protocol.MessageType;
import common.protocol.UpdateEquipmentRequest;
import ocsf.client.AbstractClient;
import server.dao.FakeEquipmentDAO;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * Test-only end-to-end demo of S2.3 over real OCSF sockets on this computer:
 * the server (with FakeEquipmentDAO) + 3 test stations that reserve item 101 at the same moment,
 * like the defense test (section 8.3.6). Expected: 1 UPDATE_SUCCESS, 2 CONFLICT, 1 broadcast to all 3,
 * identical tables on all 3 stations, and DISCONNECTED in the log when a station leaves.
 */
public class ServerRaceDemo {

    private static final int PORT = 5555;

    public static void main(String[] args) throws Exception {
        ServerEventListener console = new ConsoleServerEventListener();
        CrisisSyncServer server = new CrisisSyncServer(PORT,
                new EquipmentService(new FakeEquipmentDAO(), console), console);
        server.listen();

        List<TestStation> stations = new ArrayList<>();
        for (int station = 2; station <= 4; station++) {
            TestStation s = new TestStation("station-" + station, station);
            s.openConnection();
            s.sendToServer(new Message(MessageType.CLIENT_HELLO, s.name));
            s.sendToServer(new Message(MessageType.GET_ALL_EQUIPMENT, null));
            s.waitFor(MessageType.EQUIPMENT_LIST);
            stations.add(s);
        }

        // All 3 stations saw item 101 as Available with version 1 and press Update at the same moment
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> presses = new ArrayList<>();
        for (TestStation s : stations) {
            Thread t = new Thread(() -> {
                try {
                    start.await();
                    s.sendToServer(new Message(MessageType.UPDATE_EQUIPMENT,
                            new UpdateEquipmentRequest(101, EquipmentStatus.Reserved, s.stationId, 1)));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            t.start();
            presses.add(t);
        }
        start.countDown();
        for (Thread t : presses) {
            t.join();
        }

        int successes = 0;
        int conflicts = 0;
        List<String> finalStates = new ArrayList<>();
        for (TestStation s : stations) {
            Message result = s.waitFor(MessageType.UPDATE_SUCCESS, MessageType.CONFLICT);
            Message changed = s.waitFor(MessageType.EQUIPMENT_CHANGED);
            if (result.getType() == MessageType.UPDATE_SUCCESS) {
                successes++;
            } else {
                conflicts++;
            }
            Equipment item101 = find(changed, 101);
            finalStates.add(item101.getStatus() + " station=" + item101.getCurrentStationId()
                    + " version=" + item101.getVersion());
            System.out.println(s.name + ": " + result.getType() + " | screen after broadcast: 101 " + finalStates.getLast());
        }

        check("exactly 1 UPDATE_SUCCESS", successes == 1);
        check("exactly 2 CONFLICT", conflicts == 2);
        check("all 3 screens show the same state", finalStates.stream().distinct().count() == 1);
        check("101 is Reserved with version 2", finalStates.getFirst().startsWith("Reserved") && finalStates.getFirst().endsWith("version=2"));

        stations.getLast().closeConnection(); // the monitor must show DISCONNECTED
        Thread.sleep(500);

        for (TestStation s : stations.subList(0, 2)) {
            s.closeConnection();
        }
        Thread.sleep(500);
        server.close();
        System.out.println("END-TO-END RACE TEST PASSED");
        System.exit(0);
    }

    private static Equipment find(Message listMessage, int id) {
        @SuppressWarnings("unchecked")
        List<Equipment> table = (List<Equipment>) listMessage.getPayload();
        return table.stream().filter(e -> e.getEquipmentId() == id).findFirst().orElseThrow();
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            throw new AssertionError(name);
        }
    }

    /** A minimal OCSF client that keeps every message it receives (test only). */
    private static final class TestStation extends AbstractClient {
        final String name;
        final int stationId;
        private final List<Message> inbox = new ArrayList<>();

        TestStation(String name, int stationId) {
            super("127.0.0.1", PORT);
            this.name = name;
            this.stationId = stationId;
        }

        @Override
        protected void handleMessageFromServer(Object msg) {
            synchronized (inbox) {
                inbox.add((Message) msg);
                inbox.notifyAll();
            }
        }

        /** Waits up to 5 seconds for the first message of one of the given types and removes it. */
        Message waitFor(MessageType... types) throws InterruptedException {
            long deadline = System.currentTimeMillis() + 5000;
            synchronized (inbox) {
                while (true) {
                    for (Message m : inbox) {
                        for (MessageType t : types) {
                            if (m.getType() == t) {
                                inbox.remove(m);
                                return m;
                            }
                        }
                    }
                    long left = deadline - System.currentTimeMillis();
                    if (left <= 0) {
                        throw new AssertionError(name + ": no " + java.util.Arrays.toString(types) + " within 5 seconds");
                    }
                    inbox.wait(left);
                }
            }
        }
    }
}
