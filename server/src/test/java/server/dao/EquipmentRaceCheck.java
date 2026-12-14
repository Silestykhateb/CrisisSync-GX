package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class EquipmentRaceCheck {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        EquipmentDAO dao = new EquipmentDAOImpl();

        // Verify initial database state
        if (!matches(find(dao, 101), EquipmentStatus.Available, 1, 1)
                || !matches(find(dao, 105), EquipmentStatus.Reserved, 2, 1)
                || !matches(find(dao, 102), EquipmentStatus.Available, 1, 1)) {

            throw new IllegalStateException(
                    "Run sql/reset_demo.sql first");
        }

        System.out.println("=== EQUIPMENT RACE CHECK ===");

        // TEST 1: Three concurrent reservations
        ExecutorService executor = Executors.newFixedThreadPool(3);

        CountDownLatch ready = new CountDownLatch(3);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        int winners = 0;
        int conflicts = 0;
        int winnerStation = -1;

        try {
            for (int station = 2; station <= 4; station++) {

                final int stationId = station;

                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    return dao.updateStatus(
                            101,
                            EquipmentStatus.Reserved,
                            stationId,
                            1);
                }));
            }

            ready.await();
            start.countDown();

            for (int i = 0; i < results.size(); i++) {

                boolean success = results.get(i).get();
                int station = i + 2;

                System.out.println(
                        "Station " + station + ": " + success);

                if (success) {
                    winners++;
                    winnerStation = station;
                } else {
                    conflicts++;
                }
            }

        } finally {
            executor.shutdownNow();
        }

        Equipment item101 = find(dao, 101);

        check("TEST 1 - Concurrent reservations",
                winners == 1
                        && conflicts == 2
                        && matches(item101,
                        EquipmentStatus.Reserved,
                        winnerStation, 2),
                "Winners=" + winners
                        + ", Conflicts=" + conflicts
                        + ", Winner station=" + winnerStation
                        + ", DB: " + describe(item101));

        // TEST 2: Already reserved equipment
        boolean duplicate = dao.updateStatus(
                105, EquipmentStatus.Reserved, 3, 1);

        Equipment item105 = find(dao, 105);

        check("TEST 2 - Already reserved",
                !duplicate
                        && matches(item105,
                        EquipmentStatus.Reserved, 2, 1),
                "Result=" + duplicate
                        + ", DB: " + describe(item105));

        // TEST 3: Release with correct version
        boolean released = dao.updateStatus(
                101, EquipmentStatus.Available, 1, 2);

        item101 = find(dao, 101);

        check("TEST 3 - Release equipment",
                released
                        && matches(item101,
                        EquipmentStatus.Available, 1, 3),
                "Result=" + released
                        + ", DB: " + describe(item101));

        // TEST 4: Reject stale version
        boolean stale = dao.updateStatus(
                101, EquipmentStatus.OutOfService, 1, 2);

        item101 = find(dao, 101);

        check("TEST 4 - Stale version",
                !stale
                        && matches(item101,
                        EquipmentStatus.Available, 1, 3),
                "Result=" + stale
                        + ", DB: " + describe(item101));

        // TEST 5: OutOfService with correct version
        boolean outOfService = dao.updateStatus(
                102, EquipmentStatus.OutOfService, 1, 1);

        Equipment item102 = find(dao, 102);

        check("TEST 5 - OutOfService",
                outOfService
                        && matches(item102,
                        EquipmentStatus.OutOfService, 1, 2),
                "Result=" + outOfService
                        + ", DB: " + describe(item102));

        // Final summary
        System.out.println();
        System.out.println("=== FINAL RESULTS ===");
        System.out.println("Passed: " + passed + "/5");
        System.out.println("Failed: " + failed + "/5");

        if (failed > 0) {
            throw new AssertionError(
                    failed + " race checks failed");
        }

        System.out.println("ALL 5 TESTS PASSED");
    }

    private static Equipment find(
            EquipmentDAO dao, int id) throws Exception {

        return dao.findAll()
                .stream()
                .filter(e -> e.getEquipmentId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Equipment " + id + " not found"));
    }

    private static boolean matches(
            Equipment equipment,
            EquipmentStatus status,
            int station,
            int version) {

        return equipment.getStatus() == status
                && equipment.getCurrentStationId() == station
                && equipment.getVersion() == version;
    }

    private static String describe(Equipment equipment) {

        return "ID=" + equipment.getEquipmentId()
                + ", Status=" + equipment.getStatus()
                + ", Station=" + equipment.getCurrentStationId()
                + ", Version=" + equipment.getVersion();
    }

    private static void check(
            String name, boolean success, String details) {

        if (success) {
            passed++;
            System.out.println("PASS - " + name);
        } else {
            failed++;
            System.out.println("FAIL - " + name);
        }

        System.out.println(details);
        System.out.println();
    }
}