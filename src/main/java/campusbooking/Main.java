package campusbooking;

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
        List<Facility> seedFacilities = createSeedFacilities();

        UserRegistry users = new UserRegistry();
        FacilityCatalog facilities = new FacilityCatalog(seedFacilities);

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new UserConfirmationObserver(System.out));
        publisher.subscribe(new AuditLogObserver(System.out));

        BookingService bookings = new BookingService(users, facilities, publisher);
        CampusBookingFacade facade = new CampusBookingFacade(users, facilities, bookings);

        ConsoleView view = new ConsoleView(new Scanner(System.in), System.out);
        BookingController controller = new BookingController(facade, view);
        controller.start();
    }

    private static List<Facility> createSeedFacilities() {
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
