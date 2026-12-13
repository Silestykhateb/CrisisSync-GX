# CrisisSync — Group 15 (Assignment 2)

Distributed prototype: a JavaFX server with a live monitor and JavaFX clients that reserve equipment over **OCSF**,
with optimistic locking (`version` column) so that only one of several stations can win the same item.

| Student | Area |
|---|---|
| 1 Ayman Serhan | Server, DB and concurrency: SQL script, `DBConnection`, `EquipmentDAO` implementation · Sequence 1 |
| 2 Bashar Haj | OCSF communication and broadcast, server monitor, building the JARs · Package diagram, Sequence 2 · Product Owner |
| 3 Ehsan Shbetat | Client UI (JavaFX) · both Activity diagrams |
| 4 Silesty Khateb | Integration and testing, Class diagram, the `.vpp` · Scrum Master |

## Requirements

- **BellSoft Liberica _Full_ JDK 25** — the *Full* package includes JavaFX. A JDK without JavaFX cannot build or
  run the screens. Check it: `<jdk>/bin/java --list-modules` must list `javafx.controls`.
- IntelliJ IDEA: **File ▸ Project Structure ▸ Project ▸ SDK** = the Full JDK.
- Do not add `org.openjfx` dependencies, and keep `maven.compiler.source/target` (not `release`) in the poms of
  `client` and `server`: with `release`, javac hides the JavaFX modules of the JDK.
- **MySQL 8** on the server computer, with the database `crisissync_proto`: run `sql/crisissync_proto.sql` once
  (Student 1). `sql/reset_demo.sql` puts back the 5 seed rows (101–105, all version 1) before a rehearsal.
- The server reads the MySQL password from the environment variable **`DB_PASSWORD`** (user: `DB_USER`, default
  `root`). The password is never written in a file of the repository.

## Project layout (Maven multi-module)

| Module | Packages | What |
|---|---|---|
| `ocsf` | `ocsf.client`, `ocsf.server` | the course OCSF framework, unchanged |
| `common` | `common.entity`, `common.protocol` | `Equipment`, the enums, `Message` and the request objects |
| `server` | `server.boundary`, `server.control`, `server.dao` | `ServerApp` + monitor, `CrisisSyncServer`, `EquipmentService`, `EquipmentDAO` / `EquipmentDAOImpl`, `DBConnection` |
| `client` | `client.boundary`, `client.control` | `ClientApp` + screens, `EquipmentController`, `CrisisSyncClient` |

Diagrams (PlantUML): `docs/uml/`. Port: **5555** (the client lets the user type the IP and the port).

## Build the JARs

IntelliJ: **Maven** tool window ▸ **CrisisSync - Assignment 2 (Group 15)** ▸ **Lifecycle** ▸ **package**.

| JAR | Where | Main class |
|---|---|---|
| `G15_Prototype_Client.jar` | `client/target/` | `client.boundary.ClientApp` |
| `G15_Prototype_Server.jar` | `server/target/` | `server.boundary.ServerApp` (the MySQL driver is inside the JAR) |

## Run the JARs

Use the `java` of the **Full** JDK. The `java` on the PATH may be a JDK without JavaFX, and then the programs stop
with *"JavaFX runtime components are missing"*. Red `WARNING:` lines about a "restricted method" /
`--enable-native-access` are a normal notice of JDK 25 with JavaFX.

**1. Server** (on the computer with MySQL). Set `DB_PASSWORD` in the same window, then start the JAR and press
**Start**. The log shows `SELECT * FROM Equipment -> 5 rows` and `Server listening on port 5555`.

macOS (`read -s` asks for the password without showing it):
```
read -s "DB_PASSWORD?MySQL password: "; export DB_PASSWORD
/Library/Java/JavaVirtualMachines/liberica-jdk-25-full.jdk/Contents/Home/bin/java -jar server/target/G15_Prototype_Server.jar
```

Windows (cmd; the variable lives only in this window). When Windows Firewall asks, allow Java on the network, or
clients on other computers cannot connect:
```
set /p DB_PASSWORD=MySQL password: 
"C:\Program Files\BellSoft\LibericaJDK-25-Full\bin\java.exe" -jar G15_Prototype_Server.jar
```

**2. Clients** (any computer; one window per station). Type the IP address that the server monitor shows (on the
server computer itself: `127.0.0.1`) and port `5555`. Type the address by hand: text pasted from a chat can carry
invisible characters, and then the client cannot find the host.

macOS:
```
/Library/Java/JavaVirtualMachines/liberica-jdk-25-full.jdk/Contents/Home/bin/java -jar client/target/G15_Prototype_Client.jar
```

Windows (cmd):
```
"C:\Program Files\BellSoft\LibericaJDK-25-Full\bin\java.exe" -jar G15_Prototype_Client.jar
```

**When something fails**

| Message | Cause | Fix |
|---|---|---|
| Monitor: `START FAILED: DB_PASSWORD environment variable is not configured` | the variable is not set in this window / Run Configuration | set `DB_PASSWORD` (above) and start again |
| Monitor: `START FAILED: Access denied for user 'root'@'localhost'` | wrong password | set `DB_PASSWORD` again |
| Monitor: `START FAILED: Communications link failure` | MySQL is not running | start MySQL (macOS: System Settings ▸ MySQL) |
| Monitor: `START FAILED: Unknown database 'crisissync_proto'` | the database was not created | run `sql/crisissync_proto.sql` |
| Monitor: `Could not start the server on port 5555 … Address already in use` | another server is running | stop it (IntelliJ ⏹ or close its window) |
| Client: `Server unreachable … (Connection refused)` | the server is not started, or a firewall blocks port 5555 | press **Start** on the monitor; allow Java in the firewall |
| Client: `Server unreachable … (<the address>)` | the address cannot be resolved | type the IP address by hand |

## Run from IntelliJ (development)

| What | Class (green ▶ next to it) |
|---|---|
| Server with monitor, on MySQL | `server/src/main/java/server/boundary/ServerApp` → ▶ ▸ **Modify Run Configuration… ▸ Environment variables**: `DB_PASSWORD=<password>` → press **Start** |
| Server with monitor, without MySQL (in-memory test DAO) | `server/src/test/java/server/boundary/FakeServerApp` → press **Start** |
| Client | `client/src/main/java/client/boundary/ClientApp` → server IP, port 5555, **Connect** |
| Console test clients | `ClientProbe` (reserves item 101 once), `StayConnectedClient` (stays connected) in `client/src/test` |
| 3-station race test, no UI (in-memory DAO) | `server/src/test/java/server/control/ServerRaceDemo` |
| DAO checks on MySQL (need `DB_PASSWORD`) | `DBConnectionCheck`, `EquipmentDAOCheck`, `EquipmentOptimisticLockCheck` in `server/src/test/java/server/dao` |
