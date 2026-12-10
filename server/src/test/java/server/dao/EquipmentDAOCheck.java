
package server.dao;

import common.entity.Equipment;
import common.entity.EquipmentStatus;
import common.entity.EquipmentType;

import java.util.List;

public class EquipmentDAOCheck {

    public static void main(String[] args) {
        try {
            EquipmentDAO dao = new EquipmentDAOImpl();

            // Test 1: Read all equipment
            List<Equipment> all = dao.findAll();

            System.out.println("=== TEST 1: findAll ===");
            System.out.println("Total equipment: " + all.size());

            for (Equipment equipment : all) {
                System.out.println(equipment);
            }

            // Test 2: No filters
            List<Equipment> unfiltered = dao.findByFilter(null, null);

            System.out.println("\n=== TEST 2: No Filters ===");
            System.out.println("Results: " + unfiltered.size());

            if (all.size() != unfiltered.size()) {
                throw new AssertionError("Unfiltered result count mismatch");
            }

            // Test 3: Filter by type and status
            EquipmentType type = EquipmentType.valueOf("Ambulance");
            EquipmentStatus status = EquipmentStatus.valueOf("Available");

            List<Equipment> filtered = dao.findByFilter(type, status);

            System.out.println("\n=== TEST 3: Ambulance + Available ===");
            System.out.println("Results: " + filtered.size());

            for (Equipment equipment : filtered) {
                System.out.println(equipment);
            }

            System.out.println("\nREAD-ONLY DAO CHECKS COMPLETED");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
