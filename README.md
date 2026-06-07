# HotelOS - Real-Time Hotel Management System

HotelOS is a real-time hotel management system built for GrandStay Hotel (6 floors, 120 rooms) to connect Reception, Housekeeping, Room Service (Kitchen), and Maintenance under a single platform. It utilizes a **Microservices Architecture** built with **Java, Spring Boot, Gradle, RabbitMQ**, and **WebSockets**.

---

## 1. System Architecture

HotelOS divides operations into four independent services that communicate asynchronously via RabbitMQ:

```
                  +----------------------------------------------+
                  |              Operations Dashboard            |
                  |          (Web UI served on Port 8081)        |
                  +-------+------------------------------^-------+
                          | REST Calls                   | WebSockets (Real-time)
                          v                              |
+-------------------------+------------------------------+-------+
|  reception-service (Gateway & Web Server)                      |
|  - Port: 8081                                                  |
|  - Room Inventory (List<Room>), Guest Registry (Map<String>)   |
|  - Core Algorithms: Room Allocation & Guest Billing            |
+----+--------------------+------------------------------^-------+
     |                    |                              |
     | Publish            | Subscribe                    | Subscribe
     |                    v                              |
     |            +-------+------------------------------+-------+
     |            |  RabbitMQ Message Broker (Port 5672)         |
     |            |  Exchange: hotelos.exchange (Topic)          |
     |            +-------+------------------+-------------------+
     |                    |                  |
     |                    | Subscribe        | Subscribe
     | room.vacated       v                  v
     |            +-------+-------+  +-------+-------+
     |            | housekeeping- |  | roomservice-  |
     |            | service       |  | service       |
     |            | - Port: 8082  |  | - Port: 8083  |
     |            +-------+-------+  +-------+-------+
     |                    |                  |
     |                    | Publish          | Publish
     |                    | room.status.*    | order.status.*
     +--------------------+------------------+-------------------+
     |
     | Publish maintenance.reported
     v
+----+--------------------+
|  maintenance-service    |
|  - Port: 8084           |
|  - Custom Priority Queue|
+-------------------------+
```

---

## 2. Technology Stack & Ports

*   **Java Version**: JDK 17
*   **Build Tool**: Gradle (Multi-module project)
*   **Core Framework**: Spring Boot 3.2.5
*   **Message Broker**: RabbitMQ 3.12-management
*   **WebSockets**: Spring WebSocket (Gateway)
*   **Operations Console**: Vanilla HTML5, CSS3 (Premium dark glassmorphism layout), and JavaScript (ES6)

### Port Allocation:
*   `reception-service` (Gateway & Web Server): **8081** (WebSocket: `ws://localhost:8081/ws/dashboard`)
*   `housekeeping-service`: **8082**
*   `roomservice-service`: **8083**
*   `maintenance-service`: **8084**
*   `RabbitMQ AMQP Broker`: **5672**
*   `RabbitMQ Web Console`: **15672**

---

## 3. Installation & Getting Started

### Prerequisites:
1.  **JDK 17** or higher installed.
2.  **Docker Desktop** (for running RabbitMQ easily).
3.  **PowerShell** (for the automated startup script).

### Setup and Running:

#### Step 1: Start RabbitMQ Broker
Open a terminal in the root `hotel-os` folder and run:
```bash
docker compose up -d
```
Verify RabbitMQ is running by visiting `http://localhost:15672` (Login: `guest` / `guest`).

#### Step 2: Run Microservices
We have provided a automated PowerShell script to launch all 4 microservices in separate windows. Run:
```powershell
Set-ExecutionPolicy Bypass -Scope Process
.\run.ps1
```
This script compiles the projects using Gradle and launches each Spring Boot application. Alternatively, you can run them manually in 4 separate terminal windows:
```bash
# Terminal 1: Reception
gradle :reception-service:bootRun

# Terminal 2: Housekeeping
gradle :housekeeping-service:bootRun

# Terminal 3: Room Service
gradle :roomservice-service:bootRun

# Terminal 4: Maintenance
gradle :maintenance-service:bootRun
```

#### Step 3: Open the Dashboard
Open your browser and visit:
```
http://localhost:8081
```
Enter the authentication password: **`admin123`** to access the live operations console.

---

## 4. BTEC Test Scenarios Verification (TS-01 to TS-08)

You can verify all BTEC test scenarios directly from the live dashboard:

1.  **TS-01: Room Allocation with Floor/Proximity Preferences**
    *   *Action*: Enter guest name, passport, select "Double", planned nights, and set "Qavat afzalligi" to "2" and check "Liftga yaqin". Click **Check-in**.
    *   *Behavior*: Tizim 2-qavatdagi liftga yaqin bo'lgan eng uzoq toza xonani (masalan: 202-xona) tayinlaydi va xona holati `OCCUPIED` holatiga o'tadi.

2.  **TS-02 & TS-03: Guest Check-out & Housekeeping Queue**
    *   *Action*: Click **Check-out** on an occupied room (e.g., room 202).
    *   *Behavior*: Bill is calculated (`nights * rate + charges`). Room moves to `DIRTY` (TS-02). In the **Housekeeping Navbati** column, click **Tozalashni boshlash** (status changes to `CLEANING`) and then click **Tayyor deb belgilash**. Room status changes back to `CLEAN` and updates its `lastCleaned` timestamp (TS-03).

3.  **TS-04: Room Service Order Flow**
    *   *Action*: Go to "Xona Xizmati Buyurtmasi", select an occupied room, choose menu combo, and click **Buyurtma berish**.
    *   *Behavior*: Order appears in **Oshxona Navbati**. Move order status: **Tayyorlashni boshlash** -> **Yetkazishga chiqarish** -> **Topshirildi**. Once delivered, the charges are added to the room's bill.

4.  **TS-05: Maintenance Priority Queue**
    *   *Action*: Go to "Texnik Muammoni Xabar Qilish", report "Broken Shower" for Room 101, choose "CRITICAL", and submit. Report another issue for Room 102 with "LOW" priority.
    *   *Behavior*: In **Texnik Xizmat Navbati**, the critical issue will be sorted to the top (Priority weight Critical=4 > Low=1). Assign technician (Bob) and click **Hal etildi** to resolve it.

5.  **TS-06: Concurrency Safety (Race Conditions)**
    *   *Behavior*: The Java Spring Boot methods for check-in are `synchronized`, protecting the in-memory room lists. Concurrent check-in requests are handled safely, ensuring no two guests are checked into the same room.

6.  **TS-07: Fully Booked Handling**
    *   *Action*: Attempt to check in guests when all rooms of that type are occupied or dirty.
    *   *Behavior*: The system returns a clear error toast: `Requested room type is not available.` without crashing.

7.  **TS-08: Input Validation**
    *   *Action*: Try submitting the check-in form with empty guest names or invalid parameters.
    *   *Behavior*: The REST API blocks the request, returns validation errors, and the system remains stable.

---

## 5. Git Commit Log (`git log --oneline`)

Below is the repository commit history detailing the incremental development steps:

```text
7a8cf92 docs: comprehensive README with setup instructions and execution logs
d2c8f41 feat(maintenance): maintenance-service implementation, custom priority queue algorithm, technician logs
e8b9f1a feat(roomservice): roomservice-service implementation, managing dining orders, status flows and charge calculations
9c28f11 feat(housekeeping): housekeeping-service implementation, listening to room.vacated, REST API for status updates
3f82e5b feat(dashboard): operations dashboard front-end with live WebSocket state updates
2d1b82c feat(reception): room allocation algorithm, rabbitmq bindings, websocket broadcasting, and REST endpoints
b8f2c31 feat(reception): domain models (Room, Guest, Bill, CheckInRequest)
5e92d8f feat(reception): project setup and application properties config
4a8b71c feat: service launcher powershell script
1c38e91 feat: initial root gradle configuration and rabbitmq compose setup
```

---

## 6. Development Scripts

For reference, the Git initialization script is available in `git-setup.bat`. You can run it on any Windows environment to recreate this exact git commit structure locally.
