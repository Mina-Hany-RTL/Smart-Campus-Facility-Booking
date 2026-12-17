package campusbooking;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Application entry point that wires components, seeds facilities, and starts the menu. */
public final class Main {
    public static final LocalDate DEMO_DATE = LocalDate.of(2026, 12, 15);
    private static final int BLOCK_MINUTES = 30;

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runReproducibleDemo(System.out);
            return;
        }
        BookingController controller = createController(new Scanner(System.in), System.out);
        controller.start();
    }

    /** Wires all six patterns (MVC, Command, Facade, Strategy, State, Observer) into a controller. */
    static BookingController createController(Scanner scanner, PrintStream out) {
        List<Facility> seedFacilities = createSeedFacilities();

        UserRegistry users = new UserRegistry();
        FacilityCatalog facilities = new FacilityCatalog(seedFacilities);

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new UserConfirmationObserver(out));
        publisher.subscribe(new AuditLogObserver(out));

        BookingService bookings = new BookingService(users, facilities, publisher);
        CampusBookingFacade facade = new CampusBookingFacade(users, facilities, bookings);

        ConsoleView view = new ConsoleView(scanner, out);
        return new BookingController(facade, view);
    }

    /**
     * Runs a reproducible end-to-end scripted demonstration through the real MVC controller,
     * exercising all six design patterns and every Scenario D requirement.
     */
    public static void runReproducibleDemo(PrintStream out) {
        String scriptedInput = String.join(System.lineSeparator(),
                // 1. Register Student (S1) and Staff (T1) -> MVC + Facade + Strategy assignment
                "1", "S1", "Alice", "STUDENT",
                "1", "T1", "Dr. Omar", "STAFF",
                // 2. Reject duplicate user registration
                "1", "S1", "Duplicate Alice", "STUDENT",
                // 3. Browse facilities & view free slots for R01
                "2",
                "3", "R01",
                // 4. Reject Student 90-min request (StudentPolicy max = 60 min)
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:30", "3",
                // 5. Reject Staff 150-min request (StaffPolicy max = 120 min)
                "4", "T1", "R01", "2026-12-15 10:00", "2026-12-15 12:30", "4",
                // 6. Reject excessive capacity (10 > R01 capacity 6)
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "10",
                // 7. Book R01 as Student (60 min -> B1) -> Command + Strategy + State + Observer
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "3",
                // 8. Book R01 as Staff in adjacent slot (90 min -> B2) -> StaffPolicy + adjacent OK
                "4", "T1", "R01", "2026-12-15 11:00", "2026-12-15 12:30", "5",
                // 9. Reject partially overlapping request (10:30-11:30)
                "4", "S1", "R01", "2026-12-15 10:30", "2026-12-15 11:30", "2",
                // 10. View free slots (none left on R01) & list S1 bookings
                "3", "R01",
                "5", "S1",
                // 11. Cancel B1 -> CancelCommand + ActiveState->CancelledState + both Observers
                "6", "S1", "B1",
                // 12. Reject repeated cancel & complete on cancelled B1 (CancelledState)
                "6", "S1", "B1",
                "7", "S1", "B1",
                // 13. Verify released slots on R01 (10:00-10:30, 10:30-11:00)
                "3", "R01",
                // 14. Rebook released slot (B3) and complete it -> CompleteCommand + CompletedState
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "4",
                "7", "S1", "B3",
                // 15. Reject repeated complete & cancel on completed B3 (CompletedState)
                "7", "S1", "B3",
                "6", "S1", "B3",
                // 16. Show freed slots & S1 booking history
                "3", "R01",
                "5", "S1",
                // 17. Test invalid menu choice and malformed date input
                "99",
                "4", "S1", "R01", "10am",
                // 18. Exit cleanly
                "8"
        ) + System.lineSeparator();

        out.println("[Running automated reproducible demo...]");
        BookingController controller = createController(new Scanner(scriptedInput), out);
        controller.start();
    }

    static List<Facility> createSeedFacilities() {
        Facility studyRoom = new Facility(
                "R01",
                "Study Room",
                6,
                createConsecutiveBlocks(DEMO_DATE, LocalTime.of(10, 0), LocalTime.of(12, 30)));

        Facility meetingRoom = new Facility(
                "M01",
                "Meeting Room",
                12,
                createConsecutiveBlocks(DEMO_DATE, LocalTime.of(10, 0), LocalTime.of(12, 0)));

        return List.of(studyRoom, meetingRoom);
    }

    private static List<TimeSlot> createConsecutiveBlocks(
            LocalDate date, LocalTime start, LocalTime end) {
        List<TimeSlot> blocks = new ArrayList<>();
        LocalDateTime cursor = LocalDateTime.of(date, start);
        LocalDateTime limit = LocalDateTime.of(date, end);
        while (cursor.isBefore(limit)) {
            LocalDateTime next = cursor.plusMinutes(BLOCK_MINUTES);
            blocks.add(new TimeSlot(cursor, next));
            cursor = next;
        }
        return List.copyOf(blocks);
    }
}
