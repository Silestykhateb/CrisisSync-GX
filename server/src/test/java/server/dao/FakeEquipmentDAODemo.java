package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Test-only checks for FakeEquipmentDAO: the same 5 checks Student 1 runs on EquipmentDAOImpl,
 * so both DAOs behave the same when the server switches from the fake to the real one.
 */
public class FakeEquipmentDAODemo {

    public static void main(String[] args) throws Exception {
        EquipmentDAO dao = new FakeEquipmentDAO();

        check("findAll returns 5 rows", dao.findAll().size() == 5);
        check("filter status=Available returns 3 rows", dao.findByFilter(null, EquipmentStatus.Available).size() == 3);
        check("filter type=Bulldozer returns 1 row", dao.findByFilter(EquipmentType.Bulldozer, null).size() == 1);

        // 1) Race on item 101: three clients reserve it at the same moment for stations 2, 3 and 4
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger wins = new AtomicInteger();
        Thread[] clients = new Thread[3];
        for (int i = 0; i < 3; i++) {
            int station = i + 2;
            clients[i] = new Thread(() -> {
                try {
                    start.await();
                    if (dao.updateStatus(101, EquipmentStatus.Reserved, station, 1)) {
                        wins.incrementAndGet();
                        System.out.println("station " + station + ": SUCCESS");
                    } else {
                        System.out.println("station " + station + ": CONFLICT");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            clients[i].start();
        }
        start.countDown();
        for (Thread t : clients) {
            t.join();
        }
        Equipment item101 = find(dao, 101);
        check("race: exactly 1 winner", wins.get() == 1);
        check("race: 101 is Reserved, version 2", item101.getStatus() == EquipmentStatus.Reserved && item101.getVersion() == 2);

        // 2) Reserve an item that is already Reserved (105)
        check("reserve 105 again -> false", !dao.updateStatus(105, EquipmentStatus.Reserved, 3, 1));
        // 3) Release 101 with the right version
        check("release 101 -> true", dao.updateStatus(101, EquipmentStatus.Available, 1, 2));
        // 4) Stale version
        check("stale version on 101 -> false", !dao.updateStatus(101, EquipmentStatus.OutOfService, 1, 2));
        // 5) OutOfService with the right version
        check("102 to OutOfService -> true", dao.updateStatus(102, EquipmentStatus.OutOfService, 1, 1));

        System.out.println("ALL CHECKS PASSED");
    }

    private static Equipment find(EquipmentDAO dao, int id) throws Exception {
        return dao.findAll().stream().filter(e -> e.getEquipmentId() == id).findFirst().orElseThrow();
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) {
            throw new AssertionError(name);
        }
    }
}
