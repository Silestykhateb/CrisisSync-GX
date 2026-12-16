# SPRINT BACKLOG
## CrisisSync – Assignment 2
### Group 15

## 1. Team Members and Roles

| Student | Full Name | Student ID | College Email | Team Role | Responsibility |
|---------|-----------|------------|---------------|-----------|----------------|
| Student 1 | Ayman Serhan | 212814354 | ayman.serhan@e.braude.ac.il | Team Member | Database, MySQL, DAO, Concurrency, Sequence Diagram 1 |
| Student 2 | Bashar Haj | 214547374 | Bashar.Haj@e.braude.ac.il | Product Owner | Server, OCSF and Broadcast, Server Monitor, JAR Packaging, Repository Structure, Package Diagram, Sequence Diagram 2 |
| Student 3 | Ehsan Shbetat | 325503514 | Ehsan.Shbetat@e.braude.ac.il | Team Member | JavaFX Client UI, Activity Diagrams, Live Updates |
| Student 4 | Silesty Khateb | 314986688 | silesty.khateb@e.braude.ac.il | Scrum Master | ECB Class Diagram, UML Integration, Sprint Planning, Testing |

## 2. Scrum Responsibilities

**Product Owner:** Bashar Haj
- Defines and prioritizes the Product Backlog.
- Reviews and approves backlog items.
- Ensures alignment with project requirements.

**Scrum Master:** Silesty Khateb
- Coordinates team progress.
- Maintains the Sprint Backlog.
- Tracks tasks and their completion status.
- Coordinates integration and testing.

**Development Team:**
- Ayman Serhan
- Bashar Haj
- Ehsan Shbetat
- Silesty Khateb

## 3. Product Backlog

The Product Backlog covers the development work from Assignment 2 through Assignment 3.


Backlog priorities and ownership were reviewed and approved by the Product Owner on 15.12.2026. The actual completion status of each task is recorded in the Sprint Backlog.

| ID | Product Backlog Item | Related Use Cases / Requirements | Owner | Priority | Phase |
|---|---|---|---|---|---|
| PB-01 | Define the ECB architecture, Class Diagram and Strategy Design Pattern | UC-01–UC-30, UC-17, FR-08, FR-09 | Silesty | High | Assignment 2 |
| PB-02 | Create Activity, Sequence and Package Diagrams | UC-05, UC-07, UC-15, UC-16, UC-27 | All team members | High | Assignment 2 |
| PB-03 | Implement the MySQL database schema and Equipment DAO using JDBC | UC-08, UC-09, UC-15 | Ayman | High | Assignment 2 |
| PB-04 | Implement optimistic locking and prevent concurrent reservation conflicts | UC-15, UC-16, FR-07, NFR-04 | Ayman | High | Assignment 2 |
| PB-05 | Implement OCSF client-server communication and real-time broadcast | UC-20, FR-04 | Bashar | High | Assignment 2 |
| PB-06 | Develop JavaFX client screens for equipment management | UC-08, UC-09, UC-20 | Ehsan | High | Assignment 2 |
| PB-07 | Develop the server monitor with connected clients and request logs | UC-15, UC-16, UC-20 | Bashar | High | Assignment 2 |
| PB-08 | Integrate modules, build executable JAR files and test on four computers | UC-08, UC-15, UC-16, UC-20, NFR-04 | All team members | High | Assignment 2 |
| PB-09 | Prepare architecture documentation and Scrum Sprint Backlog | UC-01–UC-30, FR-01–FR-24 | Silesty | High | Assignment 2 |
| PB-16 | Implement atomic resource package reservation and conflict rollback | UC-15, UC-16, FR-01–FR-07, NFR-01, NFR-04–NFR-06, NFR-08, NFR-09 | Ayman | High | Assignment 3 |
| PB-22 | Implement task completion, resource release and dependent task activation | UC-27, FR-10–FR-14 | Ayman | High | Assignment 3 |
| PB-17 | Implement automatic resource allocation using Strategy and next-best alternative retries | UC-17, UC-18, FR-08, FR-09 | Bashar | High | Assignment 3 |
| PB-13 | Implement monthly resource utilization and SLA compliance reports, including automatic scheduling and report viewing | UC-05, UC-06, UC-07, FR-15–FR-24, NFR-02, NFR-07 | Bashar | High | Assignment 3 |
| PB-10 | Implement authentication, role-based authorization and user account management | UC-01, UC-02, NFR-03 | Bashar | High | Assignment 3 |
| PB-11 | Implement initial system data import and validation | UC-03 | Ayman | Medium | Assignment 3 |
| PB-12 | Implement incident history browsing and retrieval | UC-04 | Bashar | Medium | Assignment 3 |
| PB-14 | Implement equipment status updates, station transfers and crew availability management | UC-08, UC-09, UC-10 | Ayman | High | Assignment 3 |
| PB-15 | Implement incident creation, task definition, prerequisite management and cycle detection | UC-11, UC-12, UC-13, UC-14 | Bashar | High | Assignment 3 |
| PB-18 | Implement replacement equipment assignment | UC-19 | Ayman | Medium | Assignment 3 |
| PB-19 | Implement live incident and task monitoring across connected stations | UC-20 | Ehsan | High | Assignment 3 |
| PB-20 | Implement task cancellation, cascading cancellation and incident cancellation | UC-21, UC-22, UC-23 | Bashar | High | Assignment 3 |
| PB-21 | Implement incident closure, external billing settlement and rejection handling | UC-24, UC-25, UC-26 | Bashar | High | Assignment 3 |
| PB-23 | Implement equipment failure reporting, shift readiness and assigned task viewing | UC-28, UC-29, UC-30 | Ehsan | High | Assignment 3 |
| PB-24 | Integrate and validate the complete system, update UML models and prepare final deliverables | UC-01–UC-30, FR-01–FR-24 | All team members | High | Assignment 3 |


## 4. Sprint Backlog

### Sprint 1 — 20.11.2026 to 26.11.2026

**Sprint Goal:** Define the initial ECB architecture and prepare the Activity and Package Diagrams for CrisisSync.

| Task ID | Product Backlog ID | Task | Estimated Hours | Owner | End-of-Sprint Status |
|---|---|---|---|---|---|
| S1-01 | PB-01 | Define the initial ECB architecture and identify Boundary, Control and Entity classes | 5 | Silesty Khateb | Carried over |
| S1-02 | PB-02 | Create the Resource Package Reservation Activity Diagram | 5 | Ehsan Shbetat | Carried over |
| S1-03 | PB-02 | Create the SLA Report Generation Activity Diagram | 5 | Ehsan Shbetat | Carried over |
| S1-04 | PB-02 | Create the system Package Diagram and define package dependencies | 4 | Bashar Haj | Carried over |
| S1-05 | PB-09 | Define team responsibilities and initial Scrum planning | 2 | All team members | Carried over |

**Sprint 1 Review:** The planned deliverables were not confirmed complete by 26.11.2026. The remaining work was carried forward to later sprints. Statuses represent the end of Sprint 1, not the current project status.

### Sprint 2 — 27.11.2026 to 03.12.2026

**Sprint Goal:** Complete the ECB Class Diagram, integrate the Strategy Design Pattern, and prepare the two Sequence Diagrams.

| Task ID | Product Backlog ID | Task | Estimated Hours | Owner | End-of-Sprint Status |
|---|---|---|---|---|---|
| S2-01 | PB-01 | Complete the full-system ECB Class Diagram based on the 30 use cases | 10 | Silesty Khateb | Carried over |
| S2-02 | PB-01 | Integrate the AllocationStrategy Design Pattern into the Class Diagram | 3 | Silesty Khateb | Carried over |
| S2-03 | PB-02 | Create Sequence Diagram 1 for resource package reservation and concurrency conflicts | 6 | Ayman Serhan | Carried over |
| S2-04 | PB-02 | Create Sequence Diagram 2 for SLA report generation | 6 | Bashar Haj | Carried over |
| S2-05 | PB-01 | Review class names, method signatures and consistency between UML diagrams | 4 | Silesty Khateb | Carried over |

**Sprint 2 Review:** These deliverables were not confirmed complete by 03.12.2026. The remaining work was carried over to subsequent sprints. Later completion does not change the recorded end-of-sprint status.

### Sprint 3 — 04.12.2026 to 10.12.2026

**Sprint Goal:** Set up the MySQL database, implement the OCSF communication infrastructure, and develop the optimistic locking mechanism for safe concurrent equipment updates.

| Task ID | Product Backlog ID | Task | Estimated Hours | Owner | End-of-Sprint Status |
|---|---|---|---|---|---|
| S3-01 | PB-03 | Prepare the MySQL schema, equipment table and demo data scripts | 4 | Ayman Serhan | Carried over |
| S3-02 | PB-03 | Implement Equipment DAO using JDBC and PreparedStatement | 8 | Ayman Serhan | Done |
| S3-03 | PB-04 | Implement optimistic locking with a version column and conflict detection | 6 | Ayman Serhan | Done |
| S3-04 | PB-05 | Implement OCSF client-server communication and shared message contracts | 8 | Bashar Haj | Done |
| S3-05 | PB-07 | Develop the server monitor and request audit log | 6 | Bashar Haj | Done |
| S3-06 | PB-04 | Complete concurrent equipment update tests and verify conflict handling | 4 | Ayman Serhan | Carried over |
| S3-07 | PB-08 | Set up the Maven multi-module project (ocsf, common, server, client) and .gitignore | 3 | Bashar Haj | Done |
| S3-08 | PB-05 | Implement FakeEquipmentDAO with optimistic locking rules for testing | 2 | Bashar Haj | Done |
| S3-09 | PB-02 | Create both Activity Diagrams in PlantUML (carried over from Sprint 1) | 6 | Ehsan Shbetat | Done |
| S3-10 | PB-06 | Develop JavaFX client screens for connection, filtering, updates and conflict handling | 8 | Ehsan Shbetat | Done |
| S3-11 | PB-09 | Finalize team responsibilities, Scrum roles and initial planning (carried over from Sprint 1) | 2 | All team members | Done |

**Sprint 3 Review:** The JDBC DAO, optimistic locking, OCSF client-server communication, server monitor, Maven project structure, both Activity Diagrams (PlantUML), and JavaFX client screens were completed by 10.12.2026. The SQL script files and concurrent update tests were carried over to Sprint 4.

**Note:** Estimated hours are planning estimates, not actual time reports.

### Sprint 4 — 11.12.2026 to 17.12.2026

**Sprint Goal:** Complete the JavaFX prototype, real-time OCSF broadcast, UML integration, four-computer testing and Assignment 2 submission.


| Task ID | Product Backlog ID | Task | Estimated Hours | Owner | Status as of 16.12.2026 |
|---|---|---|---|---|---|
| S4-01 | PB-06 | Complete N1/N2 JavaFX fixes and verify client screens, updates, broadcast and conflict handling | 8 | Ehsan Shbetat | Done |
| S4-02 | PB-05 | Implement OCSF broadcast and server-client message handling | 6 | Bashar Haj | Done |
| S4-03 | PB-07 | Refactor the Server Monitor to use control classes only (ECB) and add a database connection check on Start | 5 | Bashar Haj | Done |
| S4-04 | PB-08 | Integrate the real MySQL EquipmentDAO with the OCSF server and verify database operations with two clients | 6 | Ayman Serhan, Bashar Haj | Done |
| S4-05 | PB-08 | Build and verify the executable server and client JAR files | 4 | Bashar Haj | Done |
| S4-06 | PB-08 | Run four-computer integration and concurrency tests | 6 | All team members | Done |
| S4-07 | PB-02 | Integrate all UML diagrams into G15_Assignment2.vpp | 8 | Silesty Khateb & Bashar Haj| Done |
| S4-08 | PB-09 | Complete ARCHITECTURE.md and SPRINT_BACKLOG.md | 5 | Silesty Khateb | Done |
| S4-09 | PB-09 | Review and approve the Product Backlog | 2 | Bashar Haj | Done |
| S4-10 | PB-08 | Prepare and verify the final Assignment 2 submission ZIP | 4 | Silesty Khateb | Done |
| S4-11 | PB-02 | Complete the Package Diagram (carried over from Sprint 1) | 4 | Bashar Haj | Done |
| S4-12 | PB-01 | Complete the full ECB Class Diagram with the Strategy Design Pattern (carried over from Sprints 1 and 2) | 13 | Silesty Khateb | Done |
| S4-13 | PB-02 | Complete Sequence Diagram 2 for SLA report generation (carried over from Sprint 2) | 6 | Bashar Haj | Done |
| S4-14 | PB-02 | Complete Sequence Diagram 1 for resource reservation and race condition (carried over from Sprint 2) | 6 | Ayman Serhan | Done |
| S4-15 | PB-03 | Complete MySQL schema and demo reset scripts (carried over from Sprint 3) | 2 | Ayman Serhan | Done |
| S4-16 | PB-04 | Complete concurrent equipment update tests on item 101 (carried over from Sprint 3) | 3 | Ayman Serhan | Done |
| S4-17 | PB-02 | Export Activity Diagrams 1 and 2 as PNG files | 1 | Ehsan Shbetat | Done |
| S4-18 | PB-09 | Prepare README.md with project build and run instructions | 2 | Bashar Haj | Done |


**Sprint 4 Review (status as of 16.12.2026):** All Sprint 4 tasks are marked Done. The final server and client JAR files were built from commit d5f6f0a and successfully verified with MySQL, two clients and live OCSF broadcast. The four-computer integration test passed on 15.12.2026 at 19:40, with three connected clients, live synchronization and concurrent updates to equipment 101 resulting in one successful update, one conflict and version 2 in MySQL. All six UML diagrams were integrated into the final Visual Paradigm model (commit 49a7741). ARCHITECTURE.md section 4.6 was updated with the successful integration test results (commit 2d9404f). The Assignment 2 submission ZIP was assembled and its contents and checksums verified on 16.12.2026. Moodle submission remains pending.

**Product Backlog Approval:** Approved by Bashar Haj (Product Owner) on 15.12.2026. The backlog items, priorities, owners and phases were reviewed against the Assignment 1 use cases and requirements.
