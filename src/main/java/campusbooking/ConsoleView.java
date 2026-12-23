package campusbooking;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/** Console view responsible for reading user input and rendering output and errors. */
public final class ConsoleView {
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm";
    public static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleView() {
        this(new Scanner(System.in), System.out);
    }

    public ConsoleView(Scanner scanner, PrintStream out) {
        this.scanner = Objects.requireNonNull(scanner, "scanner");
        this.out = Objects.requireNonNull(out, "out");
    }

    public void showWelcome(LocalDate demoDate) {
        out.println("==========================================");
        out.println("   Smart Campus Facility Booking System");
        out.println("==========================================");
        out.println("Demo date: " + demoDate + " | Date/time format: " + DATE_TIME_PATTERN);
    }

    public void showMenu() {
        out.println();
        out.println("--- Menu ---");
        out.println("1. Register user");
        out.println("2. Browse facilities");
        out.println("3. View free slots");
        out.println("4. Book facility");
        out.println("5. List user bookings");
        out.println("6. Cancel booking");
        out.println("7. Complete booking");
        out.println("8. Exit");
    }

    public String readMenuChoice() {
        return readLineOrNull("Choose an option (1-8): ");
    }

    public String readText(String prompt) {
        String value = readLineOrNull(prompt);
        if (value == null) {
            throw new IllegalStateException("Input stream ended unexpectedly.");
        }
        return value;
    }

    public UserCategory readUserCategory() {
        String raw = readText("User category (STUDENT or STAFF): ");
        try {
            return UserCategory.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid user category '" + raw + "'. Use STUDENT or STAFF.");
        }
    }

    public LocalDateTime readDateTime(String label) {
        String raw = readText(label + " (" + DATE_TIME_PATTERN + "): ");
        return LocalDateTime.parse(raw, DATE_TIME_FORMATTER);
    }

    public int readInt(String prompt) {
        String raw = readText(prompt);
        return Integer.parseInt(raw);
    }

    public void showUserRegistered(String userId, String name, UserCategory category) {
        out.println("Registered user " + userId + " (" + name + ", " + category + ").");
    }

    public void showFacilities(List<Facility> facilities) {
        out.println("Facilities:");
        if (facilities.isEmpty()) {
            out.println("  (None available)");
            return;
        }
        for (Facility facility : facilities) {
            out.println("  - " + facility.getId()
                    + " | " + facility.getType()
                    + " | Capacity: " + facility.getCapacity());
        }
    }

    public void showFreeSlots(String facilityId, List<TimeSlot> freeSlots) {
        out.println("Free slots for " + facilityId + ":");
        if (freeSlots.isEmpty()) {
            out.println("  (No free slots available)");
            return;
        }
        for (TimeSlot slot : freeSlots) {
            out.println("  - " + formatSlot(slot));
        }
    }

    public void showUserBookings(String userId, List<Booking> bookings) {
        out.println("Bookings for " + userId + ":");
        if (bookings.isEmpty()) {
            out.println("  (No bookings found)");
            return;
        }
        for (Booking booking : bookings) {
            Facility facility = booking.getFacility();
            out.println("  - " + booking.getId()
                    + " | Facility: " + facility.getId() + " (" + facility.getType() + ")"
                    + " | Time: " + formatSlot(booking.getTimeSlot())
                    + " | Attendees: " + booking.getAttendeeCount()
                    + " | Status: " + booking.getStatus());
        }
    }

    public void showMessage(String message) {
        out.println(message);
    }

    public void showError(String message) {
        out.println("Error: " + message);
    }

    private String readLineOrNull(String prompt) {
        out.println(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private String formatSlot(TimeSlot slot) {
        return slot.getStart().format(DATE_TIME_FORMATTER)
                + " to "
                + slot.getEnd().format(DATE_TIME_FORMATTER);
    }
}
