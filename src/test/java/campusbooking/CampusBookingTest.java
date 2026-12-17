package campusbooking;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Self-contained automated verification suite for the Smart Campus Facility Booking System.
 * Exercises all six design patterns (MVC, Command, Facade, Strategy, State, Observer) and all
 * Scenario D functional requirements and negative/edge cases without external test dependencies.
 */
public class CampusBookingTest {
    private static final LocalDate DATE = Main.DEMO_DATE;
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        run("1. TimeSlot invariants, duration, and half-open overlap rules",
                CampusBookingTest::testTimeSlotRules);
        run("2. Facility capacity, block alignment, and scheduled block validation",
                CampusBookingTest::testFacilityRules);
        run("3. Strategy pattern: StudentPolicy (60 min) vs StaffPolicy (120 min)",
                CampusBookingTest::testStrategyPolicies);
        run("4. UserRegistry & FacilityCatalog registration and lookup guards",
                CampusBookingTest::testRegistries);
        run("5. State pattern: Active -> Cancelled/Completed transitions and repeat rejection",
                CampusBookingTest::testStateTransitions);
        run("6. Facade + BookingService: booking, adjacent slots, overlap, capacity, and slot release",
                CampusBookingTest::testFacadeAndBookingService);
        run("7. Observer pattern: both observers react on success and emit zero events on failure",
                CampusBookingTest::testObserverReactionsAndSilentFailures);
        run("8. Command pattern: BookCommand, CancelCommand, CompleteCommand via controller path",
                CampusBookingTest::testCommands);
        run("9. End-to-end MVC scripted console walkthrough (all 6 patterns)",
                CampusBookingTest::testEndToEndMvcWalkthrough);

        System.out.println();
        System.out.println("==========================================");
        System.out.println("Test Summary: " + passed + " passed, " + failed + " failed.");
        System.out.println("==========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static List<Facility> createSeedFacilities() {
        List<TimeSlot> r01Blocks = new ArrayList<>();
        for (LocalTime t = LocalTime.of(10, 0); t.isBefore(LocalTime.of(12, 30)); t = t.plusMinutes(30)) {
            r01Blocks.add(new TimeSlot(LocalDateTime.of(DATE, t), LocalDateTime.of(DATE, t.plusMinutes(30))));
        }
        List<TimeSlot> m01Blocks = new ArrayList<>();
        for (LocalTime t = LocalTime.of(10, 0); t.isBefore(LocalTime.of(12, 0)); t = t.plusMinutes(30)) {
            m01Blocks.add(new TimeSlot(LocalDateTime.of(DATE, t), LocalDateTime.of(DATE, t.plusMinutes(30))));
        }
        return List.of(
                new Facility("R01", "Study Room", 6, r01Blocks),
                new Facility("M01", "Meeting Room", 12, m01Blocks));
    }

    private static void testTimeSlotRules() {
        TimeSlot first = slot(10, 0, 11, 0);
        TimeSlot adjacent = slot(11, 0, 12, 30);
        TimeSlot partialOverlap = slot(10, 30, 11, 30);
        TimeSlot contained = slot(10, 15, 10, 45);

        assertEquals(Duration.ofMinutes(60), first.duration(), "1-hour slot duration");
        assertEquals(Duration.ofMinutes(90), adjacent.duration(), "1.5-hour slot duration");
        assertFalse(first.overlaps(adjacent), "Adjacent slots [10:00,11:00) and [11:00,12:30) must not overlap");
        assertFalse(adjacent.overlaps(first), "Adjacent overlap check must be symmetric");
        assertTrue(first.overlaps(partialOverlap), "Partial overlap must be detected");
        assertTrue(partialOverlap.overlaps(first), "Partial overlap must be symmetric");
        assertTrue(first.overlaps(contained), "Contained slot must overlap");
        assertTrue(first.overlaps(slot(10, 0, 11, 0)), "Identical slots must overlap");

        assertThrows(IllegalArgumentException.class, () -> slot(11, 0, 10, 0),
                "End before start must fail");
        assertThrows(IllegalArgumentException.class, () -> slot(10, 0, 10, 0),
                "Zero-length slot must fail");
    }

    private static void testFacilityRules() {
        Facility studyRoom = createSeedFacilities().get(0);
        assertEquals("R01", studyRoom.getId(), "Seed study room ID");
        assertEquals(6, studyRoom.getCapacity(), "Seed study room capacity");
        assertEquals(5, studyRoom.getScheduledBlocks().size(), "R01 has 5 half-hour blocks");

        assertTrue(studyRoom.fits(1), "1 attendee fits");
        assertTrue(studyRoom.fits(6), "6 attendees fit");
        assertFalse(studyRoom.fits(0), "0 attendees rejected");
        assertFalse(studyRoom.fits(-2), "Negative attendees rejected");
        assertFalse(studyRoom.fits(7), "7 attendees exceed capacity");

        assertTrue(studyRoom.supports(slot(10, 0, 11, 0)), "Aligned 1-hour slot supported");
        assertTrue(studyRoom.supports(slot(11, 0, 12, 30)), "Aligned 1.5-hour slot supported");
        assertFalse(studyRoom.supports(slot(10, 15, 11, 15)), "Unaligned slot rejected");
        assertFalse(studyRoom.supports(slot(12, 0, 13, 0)), "Slot extending past schedule rejected");
        assertFalse(studyRoom.supports(slot(9, 0, 10, 0)), "Slot before schedule rejected");

        assertThrows(IllegalArgumentException.class,
                () -> new Facility("BAD", "Room", 4, List.of(slot(10, 0, 11, 0))),
                "Non-30-minute block must be rejected");
    }

    private static void testStrategyPolicies() {
        BookingPolicy student = new StudentPolicy();
        BookingPolicy staff = new StaffPolicy();

        student.validateDuration(Duration.ofMinutes(30));
        student.validateDuration(Duration.ofMinutes(60));
        assertThrows(IllegalArgumentException.class,
                () -> student.validateDuration(Duration.ofMinutes(61)),
                "Student 61 min rejected");
        assertThrows(IllegalArgumentException.class,
                () -> student.validateDuration(Duration.ofMinutes(90)),
                "Student 90 min rejected");
        assertThrows(IllegalArgumentException.class,
                () -> student.validateDuration(Duration.ZERO),
                "Zero duration rejected");

        staff.validateDuration(Duration.ofMinutes(90));
        staff.validateDuration(Duration.ofMinutes(120));
        assertThrows(IllegalArgumentException.class,
                () -> staff.validateDuration(Duration.ofMinutes(121)),
                "Staff 121 min rejected");
        assertThrows(IllegalArgumentException.class,
                () -> staff.validateDuration(Duration.ofMinutes(150)),
                "Staff 150 min rejected");
    }

    private static void testRegistries() {
        UserRegistry users = new UserRegistry();
        CampusUser s1 = users.register("S1", "Alice", UserCategory.STUDENT);
        CampusUser t1 = users.register("T1", "Dr. Omar", UserCategory.STAFF);

        assertTrue(s1.getPolicy() instanceof StudentPolicy, "STUDENT gets StudentPolicy");
        assertTrue(t1.getPolicy() instanceof StaffPolicy, "STAFF gets StaffPolicy");

        assertThrows(IllegalArgumentException.class,
                () -> users.register("S1", "Duplicate", UserCategory.STUDENT),
                "Duplicate user ID rejected");
        assertThrows(IllegalArgumentException.class,
                () -> users.register(" ", "Blank", UserCategory.STUDENT),
                "Blank user ID rejected");
        assertThrows(IllegalArgumentException.class,
                () -> users.requireUser("UNKNOWN"),
                "Unknown user rejected");

        FacilityCatalog catalog = new FacilityCatalog(createSeedFacilities());
        assertEquals(2, catalog.listFacilities().size(), "Two seeded facilities");
        assertEquals("R01", catalog.requireFacility("R01").getId(), "Lookup R01");
        assertThrows(IllegalArgumentException.class,
                () -> catalog.requireFacility("NOPE"),
                "Unknown facility rejected");
    }

    private static void testStateTransitions() {
        Facility room = createSeedFacilities().get(0);
        CampusUser student = new CampusUser("S1", "Alice", UserCategory.STUDENT, new StudentPolicy());

        Booking b1 = new Booking("B1", student, room, slot(10, 0, 11, 0), 2);
        assertTrue(b1.isActive(), "New booking starts ACTIVE");
        assertEquals("ACTIVE", b1.getStatus(), "Initial status is ACTIVE");

        b1.cancel();
        assertFalse(b1.isActive(), "Cancelled booking is inactive");
        assertEquals("CANCELLED", b1.getStatus(), "Status after cancel is CANCELLED");
        assertThrows(IllegalStateException.class, b1::cancel, "Double cancel throws IllegalStateException");
        assertThrows(IllegalStateException.class, b1::complete, "Completing cancelled booking throws");

        Booking b2 = new Booking("B2", student, room, slot(11, 0, 12, 0), 3);
        b2.complete();
        assertFalse(b2.isActive(), "Completed booking is inactive");
        assertEquals("COMPLETED", b2.getStatus(), "Status after complete is COMPLETED");
        assertThrows(IllegalStateException.class, b2::complete, "Double complete throws IllegalStateException");
        assertThrows(IllegalStateException.class, b2::cancel, "Cancelling completed booking throws");
    }

    private static void testFacadeAndBookingService() {
        TestHarness h = new TestHarness();
        h.facade.registerUser("S1", "Alice", UserCategory.STUDENT);
        h.facade.registerUser("T1", "Dr. Omar", UserCategory.STAFF);

        assertEquals(5, h.facade.viewFreeSlots("R01").size(), "Initially 5 free blocks on R01");

        Booking b1 = h.facade.book("S1", "R01", slot(10, 0, 11, 0), 3);
        assertEquals("B1", b1.getId(), "First booking ID is B1");
        assertEquals(3, h.facade.viewFreeSlots("R01").size(), "3 blocks remain free on R01");

        Booking b2 = h.facade.book("T1", "R01", slot(11, 0, 12, 30), 5);
        assertEquals("B2", b2.getId(), "Second booking ID is B2");
        assertEquals(0, h.facade.viewFreeSlots("R01").size(), "0 blocks remain free on R01");

        assertThrows(IllegalArgumentException.class,
                () -> h.facade.book("S1", "R01", slot(10, 30, 11, 30), 2),
                "Partial overlap rejected");

        assertThrows(IllegalArgumentException.class,
                () -> h.facade.cancel("T1", "B1"),
                "Non-owner cancellation rejected");

        h.facade.cancel("S1", "B1");
        assertEquals(2, h.facade.viewFreeSlots("R01").size(), "Cancelling B1 restores 2 free blocks");

        Booking b3 = h.facade.book("S1", "R01", slot(10, 0, 11, 0), 4);
        assertEquals(0, h.facade.viewFreeSlots("R01").size(), "Rebooking occupies blocks again");
        h.facade.complete("S1", b3.getId());
        assertEquals(2, h.facade.viewFreeSlots("R01").size(), "Completing B3 restores 2 free blocks");
        assertEquals(2, h.facade.listUserBookings("S1").size(), "S1 has 2 historical bookings (B1, B3)");
    }

    private static void testObserverReactionsAndSilentFailures() {
        TestHarness h = new TestHarness();
        h.facade.registerUser("S1", "Alice", UserCategory.STUDENT);
        h.facade.registerUser("T1", "Dr. Omar", UserCategory.STAFF);

        assertThrows(IllegalArgumentException.class,
                () -> h.facade.book("S1", "R01", slot(10, 0, 11, 30), 2),
                "Student 90-min rejected");
        assertThrows(IllegalArgumentException.class,
                () -> h.facade.book("T1", "R01", slot(10, 0, 12, 30), 2),
                "Staff 150-min rejected");
        assertThrows(IllegalArgumentException.class,
                () -> h.facade.book("S1", "R01", slot(10, 0, 11, 0), 9),
                "Excessive capacity rejected");
        assertEquals(0, h.confirmations.getConfirmations().size(), "No confirmations on rejected bookings");
        assertEquals(0, h.audit.getEntries().size(), "No audit entries on rejected bookings");

        Booking b1 = h.facade.book("S1", "R01", slot(10, 0, 11, 0), 2);
        assertEquals(1, h.confirmations.getConfirmations().size(), "1 confirmation after CREATE");
        assertEquals(1, h.audit.getEntries().size(), "1 audit entry after CREATE");
        assertTrue(h.audit.getEntries().get(0).contains("CREATED"), "Audit logs CREATED");

        h.facade.cancel("S1", b1.getId());
        assertEquals(2, h.confirmations.getConfirmations().size(), "2 confirmations after CANCEL");
        assertEquals(2, h.audit.getEntries().size(), "2 audit entries after CANCEL");
        assertTrue(h.audit.getEntries().get(1).contains("CANCELLED"), "Audit logs CANCELLED");

        assertThrows(IllegalStateException.class, () -> h.facade.cancel("S1", b1.getId()),
                "Repeated cancel rejected");
        assertEquals(2, h.confirmations.getConfirmations().size(), "No confirmation on failed repeat cancel");
        assertEquals(2, h.audit.getEntries().size(), "No audit entry on failed repeat cancel");

        Booking b2 = h.facade.book("T1", "M01", slot(10, 0, 12, 0), 10);
        h.facade.complete("T1", b2.getId());
        assertEquals(4, h.confirmations.getConfirmations().size(), "4 confirmations after COMPLETE");
        assertEquals(4, h.audit.getEntries().size(), "4 audit entries after COMPLETE");
        assertTrue(h.audit.getEntries().get(3).contains("COMPLETED"), "Audit logs COMPLETED");
    }

    private static void testCommands() {
        TestHarness h = new TestHarness();
        h.facade.registerUser("S1", "Alice", UserCategory.STUDENT);
        ConsoleView view = new ConsoleView(new Scanner(""), h.out);
        BookingController controller = new BookingController(h.facade, view);

        controller.executeCommand(new BookCommand(h.facade, "S1", "R01", slot(10, 0, 11, 0), 2));
        assertEquals(1, h.facade.listUserBookings("S1").size(), "BookCommand creates booking");
        assertEquals("ACTIVE", h.facade.listUserBookings("S1").get(0).getStatus(), "Booking is ACTIVE");

        controller.executeCommand(new CancelCommand(h.facade, "S1", "B1"));
        assertEquals("CANCELLED", h.facade.listUserBookings("S1").get(0).getStatus(),
                "CancelCommand transitions to CANCELLED");

        controller.executeCommand(new BookCommand(h.facade, "S1", "R01", slot(10, 0, 11, 0), 2));
        controller.executeCommand(new CompleteCommand(h.facade, "S1", "B2"));
        assertEquals("COMPLETED", h.facade.listUserBookings("S1").get(1).getStatus(),
                "CompleteCommand transitions to COMPLETED");
    }

    private static void testEndToEndMvcWalkthrough() {
        String scriptedInput = String.join(System.lineSeparator(),
                "1", "S1", "Alice", "STUDENT",
                "1", "T1", "Dr. Omar", "STAFF",
                "1", "S1", "Duplicate Alice", "STUDENT",
                "2",
                "3", "R01",
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:30", "3",
                "4", "T1", "R01", "2026-12-15 10:00", "2026-12-15 12:30", "4",
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "10",
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "3",
                "4", "T1", "R01", "2026-12-15 11:00", "2026-12-15 12:30", "5",
                "4", "S1", "R01", "2026-12-15 10:30", "2026-12-15 11:30", "2",
                "3", "R01",
                "5", "S1",
                "6", "S1", "B1",
                "6", "S1", "B1",
                "7", "S1", "B1",
                "3", "R01",
                "4", "S1", "R01", "2026-12-15 10:00", "2026-12-15 11:00", "4",
                "7", "S1", "B3",
                "7", "S1", "B3",
                "6", "S1", "B3",
                "3", "R01",
                "5", "S1",
                "99",
                "4", "S1", "R01", "10am",
                "8"
        ) + System.lineSeparator();

        TestHarness h = new TestHarness();
        ConsoleView view = new ConsoleView(new Scanner(scriptedInput), h.out);
        BookingController controller = new BookingController(h.facade, view);
        controller.start();

        String output = h.buffer.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Registered user S1 (Alice, STUDENT)."), "Walkthrough registers S1");
        assertTrue(output.contains("Registered user T1 (Dr. Omar, STAFF)."), "Walkthrough registers T1");
        assertTrue(output.contains("Error: Student booking duration cannot exceed 60 minutes."),
                "Walkthrough exercises StudentPolicy limit");
        assertTrue(output.contains("Error: Staff booking duration cannot exceed 120 minutes."),
                "Walkthrough exercises StaffPolicy limit");
        assertTrue(output.contains("Error: Attendee count must be between 1 and 6 for facility R01."),
                "Walkthrough exercises capacity check");
        assertTrue(output.contains("[Confirmation] User S1: booking B1 confirmed"),
                "Walkthrough fires UserConfirmationObserver for B1");
        assertTrue(output.contains("| CREATED | booking=B1 |"),
                "Walkthrough fires AuditLogObserver for B1");
        assertTrue(output.contains("booking B2 confirmed for facility R01 (2026-12-15 11:00 to 2026-12-15 12:30)"),
                "Walkthrough accepts adjacent 90-min staff booking B2");
        assertTrue(output.contains("Error: Requested time overlaps an active booking for facility R01."),
                "Walkthrough rejects partial overlap");
        assertTrue(output.contains("| CANCELLED | booking=B1 |"),
                "Walkthrough cancels B1 and publishes CANCELLED");
        assertTrue(output.contains("Error: Booking B1 is already cancelled."),
                "Walkthrough rejects repeated cancel");
        assertTrue(output.contains("Error: Booking B1 is cancelled and cannot be completed."),
                "Walkthrough rejects completing cancelled booking");
        assertTrue(output.contains("| COMPLETED | booking=B3 |"),
                "Walkthrough completes B3 and publishes COMPLETED");
        assertTrue(output.contains("Error: Booking B3 is already completed."),
                "Walkthrough rejects repeated complete");
        assertTrue(output.contains("Error: Invalid menu choice '99'."),
                "Walkthrough handles invalid menu choice cleanly");
        assertTrue(output.contains("Error: Invalid date/time format."),
                "Walkthrough handles invalid date format cleanly");
        assertTrue(output.contains("Goodbye."), "Walkthrough exits cleanly");
    }

    private static TimeSlot slot(int startHour, int startMin, int endHour, int endMin) {
        return new TimeSlot(
                LocalDateTime.of(DATE, LocalTime.of(startHour, startMin)),
                LocalDateTime.of(DATE, LocalTime.of(endHour, endMin)));
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + ex.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Expected true: " + message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError("Expected false: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError(message + " (expected " + expectedType.getSimpleName()
                    + " but threw " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")");
        }
        throw new AssertionError(message + " (expected " + expectedType.getSimpleName() + " but nothing thrown)");
    }

    private static final class TestHarness {
        final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        final PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        final UserConfirmationObserver confirmations = new UserConfirmationObserver(out);
        final AuditLogObserver audit = new AuditLogObserver(out);
        final BookingEventPublisher publisher = new BookingEventPublisher();
        final UserRegistry users = new UserRegistry();
        final FacilityCatalog facilities = new FacilityCatalog(createSeedFacilities());
        final BookingService service;
        final CampusBookingFacade facade;

        TestHarness() {
            publisher.subscribe(confirmations);
            publisher.subscribe(audit);
            this.service = new BookingService(users, facilities, publisher);
            this.facade = new CampusBookingFacade(users, facilities, service);
        }
    }
}
