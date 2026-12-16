package campusbooking;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Observer that records and prints timestamped occupancy/audit log entries. */
public final class AuditLogObserver implements BookingObserver {
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter SLOT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PrintStream out;
    private final List<String> entries = new ArrayList<>();

    public AuditLogObserver() {
        this(System.out);
    }

    public AuditLogObserver(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void onBookingChanged(BookingEvent event) {
        Objects.requireNonNull(event, "event");
        String slotText = formatSlot(event.getTimeSlot());
        String entry = "[Audit] " + event.getOccurredAt().format(TIMESTAMP_FORMATTER)
                + " | " + event.getType()
                + " | booking=" + event.getBookingId()
                + " | user=" + event.getUserId()
                + " | facility=" + event.getFacilityId()
                + " | slot=" + slotText;
        entries.add(entry);
        out.println(entry);
    }

    public List<String> getEntries() {
        return List.copyOf(entries);
    }

    private String formatSlot(TimeSlot slot) {
        return slot.getStart().format(SLOT_FORMATTER)
                + " to "
                + slot.getEnd().format(SLOT_FORMATTER);
    }
}
