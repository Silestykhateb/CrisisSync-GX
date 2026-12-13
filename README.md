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

## Project layout (Maven multi-module)

| Module | Packages | What |
|---|---|---|
| `ocsf` | `ocsf.client`, `ocsf.server` | the course OCSF framework, unchanged |
| `common` | `common.entity`, `common.protocol` | `Equipment`, the enums, `Message` and the request objects |
| `server` | `server.boundary`, `server.control`, `server.dao` | `ServerApp` + monitor, `CrisisSyncServer`, `EquipmentService`, `EquipmentDAO` |
| `client` | `client.boundary`, `client.control` | `ClientApp` + screens, `EquipmentController`, `CrisisSyncClient` |

Diagrams (PlantUML): `docs/uml/`. Port: **5555** (the client lets the user type the IP and the port).

## Build the JARs

IntelliJ: **Maven** tool window ▸ **CrisisSync - Assignment 2 (Group 15)** ▸ **Lifecycle** ▸ **package**.

| JAR | Where | Main class |
|---|---|---|
| `G15_Prototype_Client.jar` | `client/target/` | `client.boundary.ClientApp` |
| `G15_Prototype_Server.jar` | `server/target/` | `server.boundary.ServerApp` — added in S2.9 with the MySQL DAO |

## Run the JARs

Use the `java` of the **Full** JDK. The `java` on the PATH may be a JDK without JavaFX, and then the client stops
with *"JavaFX runtime components are missing"*.

**macOS**
```
/Library/Java/JavaVirtualMachines/liberica-jdk-25-full.jdk/Contents/Home/bin/java -jar client/target/G15_Prototype_Client.jar
```

**Windows (cmd)**
```
"C:\Program Files\BellSoft\LibericaJDK-25-Full\bin\java.exe" -jar G15_Prototype_Client.jar
```

Red `WARNING:` lines about a "restricted method" / `--enable-native-access` are a normal notice of JDK 25 with
JavaFX.

## Run from IntelliJ (development)

| What | Class (green ▶ next to it) |
|---|---|
| Server with monitor, on the in-memory test DAO (until the MySQL DAO is in) | `server/src/test/java/server/boundary/FakeServerApp` → press **Start** |
| Client | `client/src/main/java/client/boundary/ClientApp` → server IP, port 5555, **Connect** |
| Console test clients | `ClientProbe` (reserves item 101 once), `StayConnectedClient` (stays connected) in `client/src/test` |
| 3-station race test, no UI | `server/src/test/java/server/control/ServerRaceDemo` |
