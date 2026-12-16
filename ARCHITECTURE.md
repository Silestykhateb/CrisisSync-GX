# CrisisSync – Architecture Document

**Course:** 61756 – Engineering Methods for Software Systems Development · ORT Braude College · 2026–2027

**Assignment:** Assignment 2 – Design Model, Distributed Prototype and SCRUM

**Group:** G15

**Repository:** https://github.com/Silestykhateb/CrisisSync-GX

---

## 1. Group Details and Responsibilities

### 1.1 Team members

| Student | Full Name | Student ID | College Email | SCRUM Role |
|---|---|---|---|---|
| Student 1 | Ayman Serhan | 212814354 | ayman.serhan@e.braude.ac.il | Developer |
| Student 2 | Bashar Haj | 214547374 | Bashar.Haj@e.braude.ac.il | Product Owner |
| Student 3 | Ehsan Shbetat | 325503514 | Ehsan.Shbetat@e.braude.ac.il | Developer |
| Student 4 | Silesty Khateb | 314986688 | Silesty.khateb@e.braude.ac.il | Scrum Master |

### 1.2 Areas of responsibility

Each member owns a part of the code **and** the diagram that describes that code, so that the model matches the implementation. All members participate in reviewing all components.

| Student | Area | Code (Part B) | UML (Part A) | Documentation (Part C) |
|---|---|---|---|---|
| Ayman Serhan | Server, database and concurrency | `sql/crisissync_proto.sql`, `sql/reset_demo.sql`, `server.dao.DBConnection`, `server.dao.EquipmentDAOImpl`, optimistic locking (D1) and its verification checks | Sequence Diagram 1 – resource package reservation | Section 4 – Race Condition Prevention Mechanism |
| Bashar Haj | OCSF communication and broadcast | Contract classes (`common.entity`, `common.protocol`, abstract `EquipmentDAO`), `CrisisSyncClient`, `CrisisSyncServer`, `EquipmentService`, Server Monitor (`server.boundary`), both JAR files | Package Diagram, Sequence Diagram 2 – SLA reports; from 15.12: maintenance of the ECB Class Diagram and integration of all diagrams in `G15_Assignment2.vpp` | `README.md`, `.gitignore`, repository structure |
| Ehsan Shbetat | Client user interface (JavaFX) | `client.boundary.ClientApp`, `ConnectionScreen`, `EquipmentScreen`, `client.control.EquipmentController` | Activity Diagram 1 – reservation and completion, Activity Diagram 2 – SLA report | Sections 1–2 of this document |
| Silesty Khateb | Architecture, model, integration and testing | Integration, four-computer test plan, final submission package | ECB Class Diagram with the Strategy pattern (author); first integration of `G15_Assignment2.vpp`, handed over to Bashar on 15.12 | `SPRINT_BACKLOG.md`, Section 3 – Design Pattern, team decisions |

### 1.3 Project structure

The prototype is one Maven multi-module project:

| Module | Content |
|---|---|
| `ocsf` | OCSF base classes of the course (`AbstractClient`, `AbstractServer`) |
| `common` | Shared entities (`common.entity`) and the message protocol (`common.protocol`) |
| `server` | OCSF server, services, DAO / JDBC (the only module that accesses MySQL), Server Monitor |
| `client` | JavaFX screens (`client.boundary`) and client controllers (`client.control`) |

Other folders: `sql/` (database scripts), `docs/uml/` (PlantUML sources, PNG images and `G15_Assignment2.vpp`), `Assignment1/` (Assignment 1 deliverables, unchanged).

---

## 2. UML Design Model

The complete model is stored in one Visual Paradigm 18.1 file: [G15_Assignment2.vpp](docs/uml/G15_Assignment2.vpp).
Each diagram was drafted in PlantUML (`docs/uml/*.puml`) and imported into the model. The images below are the exported diagrams.

### 2.1 Activity Diagram 1 – Reserve Resource Package and Report Task Completion

Swimlanes separate the actors (Dispatcher, Field Commander) from the controllers (`ReservationController`, `ReservationService`, `TaskLifecycleService`). The diagram covers the Ready check, the conditional updates of the optimistic lock, the all-or-nothing rollback with a message that names the unavailable resources, audit entries written **before** the commit, and the push to all stations **after** the commit. It follows UC-15, UC-16 and UC-27 and FR-01 – FR-14.

![Activity Diagram 1 – Reserve Resource Package and Report Task Completion](docs/uml/activity1_reservation.png)

### 2.2 Activity Diagram 2 – Generate and View SLA Compliance Report

Swimlanes separate the actors (System Administrator, Month-End Scheduler) from the controllers (`ReportsController`, `SLAReportService`). The automatic and on-demand branches merge before the computation; role and month checks belong to the on-demand branch, and up to three retries belong to the automatic branch. It follows UC-07 and UC-05 and FR-15 – FR-24 and NFR-07.

![Activity Diagram 2 – Generate and View SLA Compliance Report](docs/uml/activity2_sla_report.png)

### 2.3 Class Diagram (ECB)

The static structure of the whole CrisisSync system in the Entity–Control–Boundary pattern, including the OCSF base classes, the JavaFX and DAO/JDBC layers, and the Strategy design pattern for automatic allocation (Section 3).

![ECB Class Diagram](docs/uml/class_diagram.png)

### 2.4 Sequence Diagram 1 – Reserve Resource Package (including the race condition)

Successful reservation with broadcast, the race condition between two clients (one wins, the other receives a conflict and the transaction is rolled back), task cancellation, and task completion with resource release.

![Sequence Diagram 1 – Reserve Resource Package](docs/uml/sequence1_reservation.png)

### 2.5 Sequence Diagram 2 – Produce and View SLA Reports

Producing and viewing reports for different months, including on-demand production for a selected past month.

![Sequence Diagram 2 – SLA Reports](docs/uml/sequence2_sla_report.png)

### 2.6 Package Diagram

The layered architecture: `client.boundary`, `client.control`, `common.entity`, `common.protocol`, `server.control`, `server.dao`, `server.boundary` and the infrastructure packages `ocsf`, `javafx`, `jdbc`, with `<<import>>` / `<<access>>` dependencies in one direction only and no cycles.

![Package Diagram](docs/uml/package_diagram.png)

---

## 3. Design Pattern

### 3.1 Selected Design Pattern – Strategy

The Strategy Design Pattern is used in CrisisSync to support automatic resource allocation (UC-17).

The pattern allows the system to select different resource allocation algorithms without changing the main allocation process.

### 3.2 Pattern Structure

- **AllocationStrategy:** An abstract strategy that defines `select(task, candidates)` for selecting resources.
- **FirstAvailableStrategy:** Selects suitable available resources using the first-available approach.
- **NearestAvailableStrategy:** Selects suitable available resources based on their proximity.
- **AllocationService:** Holds an `AllocationStrategy` reference and uses it to allocate resources. The strategy can be changed using `setStrategy()`.
- **ReservationService:** Requests automatic allocation through `AllocationService`.

### 3.3 Benefits

The Strategy pattern separates the allocation algorithm from the allocation process.

It improves flexibility and maintainability because new allocation strategies can be added without changing `AllocationService`.

The pattern is included in the ECB Class Diagram as part of the full-system design. Its implementation is planned for Assignment 3.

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


**Status names (Assignment 1 and Assignment 2).** The prototype table and the UML model use short status names. They correspond to the resource statuses of Assignment 1 as follows:

| Assignment 1 status | Prototype table and UML model |
|---|---|
| Available | `Available` (`EquipmentStatus`, `CrewStatus`) |
| Reserved to task | `Reserved` (`EquipmentStatus`, `CrewStatus`) |
| Faulty / Under repair (equipment) | `OutOfService` (`EquipmentStatus`) |
| Unavailable (personnel) | `Unavailable` (`CrewStatus`). It does not appear in the prototype table, which holds equipment only |


### 4.6 Verification and Test Results

The following tests were executed successfully:

| Test | Result |
|---|---|
| DBConnectionCheck | PASS |
| EquipmentDAOCheck | PASS |
| EquipmentOptimisticLockCheck | PASS |
| EquipmentRaceCheck | 5/5 PASS |
| ServerRaceDemo | 4/4 PASS |
| Four-computer integration test (15.12.2026, 19:40) | PASS – Real MySQL server, three connected clients, live synchronization, and concurrent updates to equipment 101: one success, one conflict, version 2 in MySQL. |

EquipmentRaceCheck verified concurrent reservations, duplicate reservation rejection, equipment release, stale-version rejection and OutOfService updates using MySQL.

ServerRaceDemo verified OCSF communication with three concurrent test clients using FakeEquipmentDAO. Exactly one request succeeded, two requests received conflicts, and all three clients received a consistent state for equipment 101.

The full-system package transaction and lock timeout handling (Section 4.4) require separate verification when the full system is implemented. Four-computer integration test results from 15.12.2026 at 19:40 confirmed successful OCSF integration with the real MySQL DAO, including live synchronization across three clients, one successful update, one conflict, and version 2 for equipment 101 in MySQL.
