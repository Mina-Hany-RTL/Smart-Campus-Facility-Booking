# Smart Campus Facility Booking System

> **Course:** CSE336s — Software Design Patterns (Fall 2026)  
> **Institution:** Faculty of Engineering, Ain Shams University  
> **Assigned Scenario:** Scenario D — Campus Facility Booking  
> **Language & Toolchain:** Java 17 (Maven / NetBeans compatible; verified with JDK 25 targeting `--release 17`)

---

## 1. Team Members & Responsibilities

| Member Name | Student ID | Architectural Role | Primary Owned Files (`package campusbooking`) |
| :--- | :--- | :--- | :--- |
| **Verina Hany Abdelmalek Mikhael** | `2300394` | Member 1 — MVC + Command | `Main.java`, `ConsoleView.java`, `BookingController.java`, `BookingCommand.java`, `BookCommand.java`, `CancelCommand.java`, `CompleteCommand.java` |
| **Abdalla Ragaee Ahmed Rateb** | `2301025` | Member 2 — Application Model + Facade | `CampusBookingFacade.java`, `BookingService.java`, `FacilityCatalog.java`, `UserRegistry.java` |
| **Mina Moheb Abdelshaheed** | `2300700` | Member 3 — Booking Domain + Strategy | `CampusUser.java`, `UserCategory.java`, `Facility.java`, `TimeSlot.java`, `BookingPolicy.java`, `StudentPolicy.java`, `StaffPolicy.java`, `Booking.java` (domain fields) |
| **Mariam Emad Ibrahim Halim** | `2300450` | Member 4 — State + Lifecycle | `BookingState.java`, `ActiveState.java`, `CancelledState.java`, `CompletedState.java`, `Booking.java` (lifecycle state delegation) |
| **Mina Hany Eid Wahib** | `2300434` | Member 5 — Observer + Events & Integration | `BookingEvent.java`, `BookingEventType.java`, `BookingObserver.java`, `BookingEventPublisher.java`, `UserConfirmationObserver.java`, `AuditLogObserver.java`, `pom.xml` |

---

## 2. Project Overview

The **Smart Campus Facility Booking System** is a cohesive, in-memory Java console application for reserving shared campus rooms (study rooms and meeting rooms). It is structured around **six integrated Gang-of-Four / architectural design patterns** (3 compulsory + 3 additional) with strict separation of concerns:

- **Maintain facilities** with ID, type, attendee capacity, and sorted, non-overlapping 30-minute availability blocks.
- **Register users** (`STUDENT` or `STAFF`), automatically assigning each user's duration policy, and let them browse facilities and view free slots.
- **Create bookings** covering consecutive scheduled blocks, enforcing capacity limits, category-based duration limits, and half-open interval overlap checks (rejecting partial/full overlaps while allowing adjacent slots).
- **Cancel or complete bookings** with explicit lifecycle state transitions that automatically release slots back into availability and reject repeated/invalid state changes.
- **Broadcast booking events** (`CREATED`, `CANCELLED`, `COMPLETED`) to independent observers (user confirmation output and timestamped audit log), emitting **zero events** whenever an operation is rejected.

### Seeded Sample Data (at Startup)

Fixed demo date: **`2026-12-15`** | Input date/time format: **`yyyy-MM-dd HH:mm`**

| Facility ID | Type | Capacity | Scheduled 30-Minute Blocks |
| :--- | :--- | :---: | :--- |
| `R01` | Study Room | 6 | `10:00–10:30`, `10:30–11:00`, `11:00–11:30`, `11:30–12:00`, `12:00–12:30` (2.5 hrs total) |
| `M01` | Meeting Room | 12 | `10:00–10:30`, `10:30–11:00`, `11:00–11:30`, `11:30–12:00` (2.0 hrs total) |

---

## 3. Architecture & Design Patterns Summary

All six required patterns are integrated into a single runtime flow (meeting both the compulsory set `{MVC, Strategy, Observer}` and the breadth condition of at least two patterns from `{Command, State, Proxy, Adapter, Template Method, Composite, Iterator}`):

| # | Pattern | Category | Roles & Concrete Classes | Design Problem Solved |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **MVC** | Compulsory | **View:** `ConsoleView`<br>**Controller:** `BookingController`<br>**Model:** `CampusBookingFacade` + Services (`BookingService`, `FacilityCatalog`, `UserRegistry`) + Domain (`Booking`, `Facility`, `CampusUser`, `TimeSlot`, `UserCategory`) + Policies/States/Observers<br>**Composition Root:** `Main` | Separates console I/O, formatting, and input parsing from business rules and persistence so UI changes never affect domain logic. |
| 2 | **Strategy** | Compulsory | **Strategy:** `BookingPolicy`<br>**Concrete Strategies:** `StudentPolicy` (max 60 min), `StaffPolicy` (max 120 min)<br>**Context:** `CampusUser` (assigned in `UserRegistry`, invoked in `BookingService`) | Eliminates user-category `if/switch` branching inside `BookingService`; adding new duration policies requires only a new `BookingPolicy` implementation. |
| 3 | **Observer** | Compulsory | **Subject:** `BookingEventPublisher`<br>**Observer:** `BookingObserver`<br>**Concrete Observers:** `UserConfirmationObserver`, `AuditLogObserver`<br>**Event Payload:** `BookingEvent`, `BookingEventType` | Decouples `BookingService` from downstream reactions (user confirmations and occupancy/audit logging); new subscribers attach without modifying booking logic. |
| 4 | **Command** | Additional (Breadth #1) | **Command:** `BookingCommand`<br>**Concrete Commands:** `BookCommand`, `CancelCommand`, `CompleteCommand`<br>**Invoker:** `BookingController` (`executeCommand`)<br>**Receiver:** `CampusBookingFacade` | Encapsulates every state-changing operation and its parameters as an object executed through a single uniform controller dispatch path. |
| 5 | **State** | Additional (Breadth #2) | **State:** `BookingState`<br>**Concrete States:** `ActiveState`, `CancelledState`, `CompletedState`<br>**Context:** `Booking` | Localizes lifecycle rules (`ACTIVE → CANCELLED`, `ACTIVE → COMPLETED`) inside dedicated state classes, rejecting invalid repeat transitions cleanly without status conditionals. |
| 6 | **Facade** | Additional (#3) | **Facade:** `CampusBookingFacade`<br>**Subsystem:** `UserRegistry`, `FacilityCatalog`, `BookingService` | Provides the controller and commands with one unified, clean API instead of coupling presentation code to three internal service classes. |

---

## 4. Repository Structure

```text
Smart-Campus-Facility-Booking/
├── pom.xml                                        # Maven / NetBeans project descriptor (Java 17)
├── README.md                                      # Project documentation, setup, and demo walkthrough
├── docs/
│   ├── UML_Class_Diagram.png                      # High-resolution full project UML class diagram
│   ├── UML_Class_Diagram.svg                      # Scalable vector UML class diagram
│   └── Smart_Campus_Facility_Booking_Report.pdf   # 3–5 page formal design report with cover page
└── src/
    ├── main/java/campusbooking/
    │   ├── Main.java                              # Composition root: seeds R01/M01, wires patterns, supports --demo
    │   ├── ConsoleView.java                       # MVC View: console prompts, parsing, formatted output
    │   ├── BookingController.java                 # MVC Controller & Command Invoker: 8-option menu + error handling
    │   ├── BookingCommand.java                    # Command interface: execute()
    │   ├── BookCommand.java                       # Concrete Command -> facade.book(...)
    │   ├── CancelCommand.java                     # Concrete Command -> facade.cancel(...)
    │   ├── CompleteCommand.java                   # Concrete Command -> facade.complete(...)
    │   ├── CampusBookingFacade.java               # Facade: single application entry point
    │   ├── BookingService.java                    # Core service: validates rules, manages bookings, publishes events
    │   ├── FacilityCatalog.java                   # In-memory repository of seeded facilities
    │   ├── UserRegistry.java                      # In-memory user registry assigning StudentPolicy / StaffPolicy
    │   ├── Booking.java                           # Domain entity & State Context
    │   ├── CampusUser.java                        # Immutable user entity & Strategy Context
    │   ├── UserCategory.java                      # Enum: STUDENT, STAFF
    │   ├── Facility.java                          # Immutable facility with capacity & sorted 30-min blocks
    │   ├── TimeSlot.java                          # Immutable half-open interval [start, end) with overlap logic
    │   ├── BookingPolicy.java                     # Strategy interface: validateDuration(Duration)
    │   ├── StudentPolicy.java                     # Concrete Strategy: <= 60 minutes
    │   ├── StaffPolicy.java                       # Concrete Strategy: <= 120 minutes
    │   ├── BookingState.java                      # State interface: cancel, complete, isActive, getStatus
    │   ├── ActiveState.java                       # Concrete State: allows cancel() and complete()
    │   ├── CancelledState.java                    # Concrete State: terminal, releases slot, rejects repeats
    │   ├── CompletedState.java                    # Concrete State: terminal, releases slot, rejects repeats
    │   ├── BookingEventType.java                  # Enum: CREATED, CANCELLED, COMPLETED
    │   ├── BookingEvent.java                      # Immutable event snapshot with timestamp
    │   ├── BookingObserver.java                   # Observer interface: onBookingChanged(BookingEvent)
    │   ├── BookingEventPublisher.java             # Subject: subscribe, unsubscribe, publish
    │   ├── UserConfirmationObserver.java          # Concrete Observer #1: prints & records user confirmations
    │   └── AuditLogObserver.java                  # Concrete Observer #2: prints & records timestamped audit logs
    └── test/java/campusbooking/
        └── CampusBookingTest.java                 # Self-contained automated verification suite (9 test groups)
```

---

## 5. Prerequisites & How to Build, Run, and Test

### Java Version
- **Target / Source Level:** Java 17 (`<maven.compiler.release>17</maven.compiler.release>`)
- **Verified On:** Oracle JDK `25.0.1` compiling with `--release 17` (zero warnings under `-Xlint:all`)
- **External Dependencies:** None (100% standard Java SE library)

### Option A — NetBeans IDE (Recommended for Course Submission)
1. Open **Apache NetBeans** → **File → Open Project…** and select the `Smart-Campus-Facility-Booking` folder (detected automatically via `pom.xml`).
2. Press **F6** (Run Project) to launch `campusbooking.Main` in interactive console mode.
3. To run the automated test suite inside NetBeans, right-click `src/test/java/campusbooking/CampusBookingTest.java` → **Run File** (`Shift+F6`).

### Option B — Command Line with `javac` / `java` (No Maven Required)

From inside the `Smart-Campus-Facility-Booking` directory:

**Windows (PowerShell):**
```powershell
# 1. Compile main sources (Java 17 bytecode)
New-Item -ItemType Directory -Force -Path target/classes, target/test-classes | Out-Null
javac --release 17 -d target/classes (Get-ChildItem src/main/java/campusbooking/*.java)

# 2. Run interactive console application
java -cp target/classes campusbooking.Main

# 3. OR run the one-command reproducible demonstration (all 6 patterns)
java -cp target/classes campusbooking.Main --demo

# 4. Compile & run the automated verification test suite
javac --release 17 -cp target/classes -d target/test-classes src/test/java/campusbooking/CampusBookingTest.java
java -cp "target/classes;target/test-classes" campusbooking.CampusBookingTest
```

**macOS / Linux (Bash):**
```bash
mkdir -p target/classes target/test-classes
javac --release 17 -d target/classes src/main/java/campusbooking/*.java

# Interactive mode
java -cp target/classes campusbooking.Main

# Reproducible automated demo mode
java -cp target/classes campusbooking.Main --demo

# Automated test suite
javac --release 17 -cp target/classes -d target/test-classes src/test/java/campusbooking/CampusBookingTest.java
java -cp "target/classes:target/test-classes" campusbooking.CampusBookingTest
```

### Option C — Apache Maven CLI
```bash
mvn compile exec:java
# Reproducible demo mode:
mvn compile exec:java -Dexec.args="--demo"
```

---

## 6. Exact Demonstration Sequence (Features & All 6 Patterns)

Use either `java -cp target/classes campusbooking.Main --demo` for an automatic replay, or follow the exact interactive sequence below during the live discussion:

| Step | Menu Option | Exact Inputs | Expected Output / Behavior | Patterns Exercised |
| :-: | :-: | :--- | :--- | :--- |
| **1** | `1` (Register user) | `S1` → `Alice` → `STUDENT` | `Registered user S1 (Alice, STUDENT).` Assigns `StudentPolicy` (60-min max). | **MVC**, **Facade**, **Strategy** |
| **2** | `1` (Register user) | `T1` → `Dr. Omar` → `STAFF` | `Registered user T1 (Dr. Omar, STAFF).` Assigns `StaffPolicy` (120-min max). | **MVC**, **Facade**, **Strategy** |
| **3** | `1` (Duplicate user) | `S1` → `Duplicate Alice` → `STUDENT` | `Error: User ID already registered: S1` (returns cleanly to menu). | **MVC**, **Facade** |
| **4** | `2` (Browse facilities) | *(none)* | Lists `R01` (Study Room, cap 6) and `M01` (Meeting Room, cap 12). | **MVC**, **Facade** |
| **5** | `3` (View free slots) | `R01` | Shows all 5 free 30-min blocks on `2026-12-15` (`10:00`–`12:30`). | **MVC**, **Facade** |
| **6** | `4` (Student > 60 min) | `S1`, `R01`, `2026-12-15 10:00`, `2026-12-15 11:30`, `3` | `Error: Student booking duration cannot exceed 60 minutes.` **0 observer events.** | **Command**, **Strategy** (`StudentPolicy`) |
| **7** | `4` (Staff > 120 min) | `T1`, `R01`, `2026-12-15 10:00`, `2026-12-15 12:30`, `4` | `Error: Staff booking duration cannot exceed 120 minutes.` **0 observer events.** | **Command**, **Strategy** (`StaffPolicy`) |
| **8** | `4` (Over capacity) | `S1`, `R01`, `2026-12-15 10:00`, `2026-12-15 11:00`, `10` | `Error: Attendee count must be between 1 and 6 for facility R01.` **0 observer events.** | **Command**, **Facade** |
| **9** | `4` (Valid student book) | `S1`, `R01`, `2026-12-15 10:00`, `2026-12-15 11:00`, `3` | Booking `B1` created (`ACTIVE`). Both `[Confirmation]` and `[Audit] ... CREATED` print. | **MVC**, **Command**, **Facade**, **Strategy**, **State**, **Observer** |
| **10** | `4` (Valid staff adjacent) | `T1`, `R01`, `2026-12-15 11:00`, `2026-12-15 12:30`, `5` | Booking `B2` created (`ACTIVE`, 90 min ≤ 120 min, adjacent to `B1` allowed). Both observers print. | **Command**, **Strategy** (`StaffPolicy`), **Observer** |
| **11** | `4` (Partial overlap) | `S1`, `R01`, `2026-12-15 10:30`, `2026-12-15 11:30`, `2` | `Error: Requested time overlaps an active booking for facility R01.` **0 observer events.** | **Command**, **Facade** |
| **12** | `3` & `5` (Inspect state) | Free slots: `R01`; List bookings: `S1` | `R01` shows `(No free slots available)`; `S1` lists `B1` with `Status: ACTIVE`. | **MVC**, **Facade**, **State** |
| **13** | `6` (Cancel booking) | `S1`, `B1` | `B1` transitions `ACTIVE → CANCELLED`; both `[Confirmation]` and `[Audit] ... CANCELLED` print. | **Command** (`CancelCommand`), **State** (`ActiveState` → `CancelledState`), **Observer** |
| **14** | `6` & `7` (Repeat actions) | Cancel `S1`/`B1`; Complete `S1`/`B1` | Rejected by `CancelledState` (`already cancelled` / `cannot be completed`). **0 observer events.** | **Command**, **State** (`CancelledState`) |
| **15** | `3` (Verify slot release) | `R01` | Shows `10:00–10:30` and `10:30–11:00` are free again! | **Facade**, **State** (`isActive() == false`) |
| **16** | `4` & `7` (Rebook & complete) | Book `S1` `R01` `10:00–11:00` (`4`) → `B3`; Complete `S1`, `B3` | `B3` created then transitions `ACTIVE → COMPLETED`; both observers print for each; slots freed again. | **Command** (`CompleteCommand`), **State** (`CompletedState`), **Observer** |
| **17** | `7` & `6` (Completed repeats) | Complete `S1`/`B3`; Cancel `S1`/`B3` | Rejected by `CompletedState` (`already completed` / `cannot be cancelled`). **0 observer events.** | **State** (`CompletedState`) |
| **18** | `99` & bad date `10am` | Choice `99`; then Option `4` with start `10am` | Clear UI validation errors printed by `ConsoleView`; loop continues cleanly; Option `8` exits with `Goodbye.` | **MVC** (`BookingController` + `ConsoleView`) |

---

## 7. Deliverables Included

- **Source Code & Tests:** Complete NetBeans/Maven Java 17 project (`src/main/java/campusbooking/` + `src/test/java/campusbooking/CampusBookingTest.java`).
- **UML Class Diagram:** [`docs/UML_Class_Diagram.png`](docs/UML_Class_Diagram.png) (and scalable [`docs/UML_Class_Diagram.svg`](docs/UML_Class_Diagram.svg)) showing all 29 production types (23 classes, 4 interfaces, 2 enums), fields, methods, visibility modifiers, explicit MVC boundaries, and all six design patterns.
- **Design Report (3–5 pages):** [`docs/Smart_Campus_Facility_Booking_Report.pdf`](docs/Smart_Campus_Facility_Booking_Report.pdf) covering the problem overview, six design problems & justifications, pattern-role-to-class traceability, demo instructions, and member contributions.
- **README:** This document (`README.md`).
