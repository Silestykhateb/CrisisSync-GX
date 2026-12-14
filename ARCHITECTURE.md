## 4. Race Condition Prevention Mechanism

### 4.1 Selected Approach – Optimistic Locking (D1 – Option A)

Group 15 selected Optimistic Locking to prevent concurrent reservations of the same resource.

Each equipment record contains a `version` field. Every successful update increments this field by one. Clients send the expected version with each update request.

This approach was selected instead of pessimistic locking because it is simpler and avoids a separate locking query before the update.

### 4.2 Database Implementation

The mechanism is implemented in `server.dao.EquipmentDAOImpl` through the `updateStatus()` method.

For reservation requests, the following conditional SQL statement is executed:

```sql
UPDATE Equipment
SET status = ?,
    current_station_id = ?,
    last_status_update = NOW(),
    version = version + 1
WHERE equipment_id = ?
  AND status = 'Available'
  AND version = ?;
```

The update succeeds only when the equipment is available and its version matches the expected version.

For other status updates, including equipment release and OutOfService, the version condition is checked without requiring the equipment to be available.

The DAO uses JDBC PreparedStatement and returns:

- `true` when exactly one row is updated.
- `false` when no row is updated.

### 4.3 Concurrent Reservation Scenario

Assume three stations attempt to reserve equipment 101 using expected version 1.

| Step | Station | Operation | Result | Database Version |
|---|---|---|---|---|
| 1 | All stations | Read equipment 101 | Available | 1 |
| 2 | Station 2 | Conditional UPDATE | Success | 2 |
| 3 | Station 3 | Conditional UPDATE | Conflict | 2 |
| 4 | Station 4 | Conditional UPDATE | Conflict | 2 |

MySQL locks the affected row during the UPDATE operation. Once the first update succeeds, the remaining requests no longer match the expected version.

Therefore, only one station can successfully reserve the equipment.

The winning station receives `UPDATE_SUCCESS`. The losing stations receive `CONFLICT`. The server broadcasts the updated equipment state using `EQUIPMENT_CHANGED`, allowing all connected stations to refresh their displayed data.

### 4.4 Full-System Transaction Design

The prototype implements atomic reservation of a single equipment item. The full-system design extends this mechanism to complete resource packages, as represented in Sequence Diagram 1.

The planned transaction flow is:

1. Begin a single database transaction.
2. Execute conditional UPDATE statements for all required resources in ascending resource-ID order.
3. If any UPDATE affects zero rows, roll back the entire transaction and report the conflict.
4. If all updates succeed, update the task state to Active and record the audit entries.
5. Commit the transaction.
6. Broadcast the updated states to the relevant clients.

This preserves the all-or-nothing reservation requirement.

### 4.5 Traceability to Assignment 1

| Requirement | Design Compliance |
|---|---|
| UC-15, steps 4–5 | The conditional UPDATE acquires the database row lock and checks availability and version, replacing the separate SELECT FOR UPDATE operation. |
| UC-16 | A conflicting resource triggers a complete rollback in the full-system transaction design. |
| FR-02 | No partial resource package reservation is permitted. |
| FR-07 | At most one concurrent reservation succeeds. |
| NFR-04 | Version checking prevents double reservations. The required 1,000-pair reliability test remains to be verified. |
| NFR-05 | The full-system design specifies a five-second database lock wait timeout followed by transaction rollback. |

For NFR-05, the planned database session configuration is:

```sql
SET SESSION innodb_lock_wait_timeout = 5;
```

The full-system transaction handler must explicitly roll back the transaction when a lock timeout occurs.

### 4.6 Verification and Test Results

The following tests were executed successfully:

| Test | Result |
|---|---|
| DBConnectionCheck | PASS |
| EquipmentDAOCheck | PASS |
| EquipmentOptimisticLockCheck | PASS |
| EquipmentRaceCheck | 5/5 PASS |
| ServerRaceDemo | 4/4 PASS |

EquipmentRaceCheck verified concurrent reservations, duplicate reservation rejection, equipment release, stale-version rejection and OutOfService updates using MySQL.

ServerRaceDemo verified OCSF communication with three concurrent test clients using FakeEquipmentDAO. Exactly one request succeeded, two requests received conflicts, and all three clients received a consistent state for equipment 101.

The full-system package transaction, lock timeout handling and integrated OCSF testing with the real MySQL DAO require separate verification.