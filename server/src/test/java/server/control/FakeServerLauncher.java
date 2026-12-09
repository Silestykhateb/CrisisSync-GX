package server.control;

import server.dao.FakeEquipmentDAO;

import java.util.concurrent.CountDownLatch;

/**
 * Test-only launcher: runs the real CrisisSyncServer with FakeEquipmentDAO until it is stopped
 * (the red square in IntelliJ). Lets the client screens be tested against a real server
 * before the MySQL DAO and the server monitor are ready.
 * Optional program argument: the port (default 5555, decision D7).
 */
public class FakeServerLauncher {

    public static void main(String[] args) throws Exception {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : 5555;
        ServerEventListener console = new ConsoleServerEventListener();
        CrisisSyncServer server = new CrisisSyncServer(port,
                new EquipmentService(new FakeEquipmentDAO(), console), console);
        server.listen();
        console.onLog("FakeServerLauncher is running with FakeEquipmentDAO - stop it with the red square");
        new CountDownLatch(1).await(); // keep the program running until it is stopped
    }
}
