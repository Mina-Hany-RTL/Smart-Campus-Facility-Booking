package campusbooking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Application entry point that seeds sample facilities, wires all patterns, and starts the menu. */
public class Main {
    public static final LocalDate DEMO_DATE = LocalDate.of(2026, 12, 23);

    public static void main(String[] args) {
        // 1. Seed sample facilities with consecutive 30-minute time blocks
        List<TimeSlot> r01Blocks = new ArrayList<>();
        for (LocalTime t = LocalTime.of(10, 0); t.isBefore(LocalTime.of(12, 30)); t = t.plusMinutes(30)) {
            r01Blocks.add(new TimeSlot(LocalDateTime.of(DEMO_DATE, t), LocalDateTime.of(DEMO_DATE, t.plusMinutes(30))));
        }

        List<TimeSlot> m01Blocks = new ArrayList<>();
        for (LocalTime t = LocalTime.of(10, 0); t.isBefore(LocalTime.of(12, 0)); t = t.plusMinutes(30)) {
            m01Blocks.add(new TimeSlot(LocalDateTime.of(DEMO_DATE, t), LocalDateTime.of(DEMO_DATE, t.plusMinutes(30))));
        }

        Facility studyRoom = new Facility("R01", "Study Room", 6, r01Blocks);
        Facility meetingRoom = new Facility("M01", "Meeting Room", 12, m01Blocks);

        // 2. Wire Model layer (registries, observers, booking service, and facade)
        UserRegistry users = new UserRegistry();
        FacilityCatalog facilities = new FacilityCatalog(List.of(studyRoom, meetingRoom));

        BookingEventPublisher publisher = new BookingEventPublisher();
        publisher.subscribe(new UserConfirmationObserver(System.out));
        publisher.subscribe(new AuditLogObserver(System.out));

        BookingService bookings = new BookingService(users, facilities, publisher);
        CampusBookingFacade facade = new CampusBookingFacade(users, facilities, bookings);

        // 3. Wire View & Controller (MVC) and start the interactive menu
        ConsoleView view = new ConsoleView(new Scanner(System.in), System.out);
        BookingController controller = new BookingController(facade, view);
        controller.start();
    }
}
