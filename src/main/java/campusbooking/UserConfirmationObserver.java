package campusbooking;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Observer that emits and records user-facing booking confirmations. */
public final class UserConfirmationObserver implements BookingObserver {
    private static final DateTimeFormatter SLOT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PrintStream out;
    private final List<String> confirmations = new ArrayList<>();

    public UserConfirmationObserver() {
        this(System.out);
    }

    public UserConfirmationObserver(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out");
    }

    @Override
    public void onBookingChanged(BookingEvent event) {
        Objects.requireNonNull(event, "event");
        String slotText = formatSlot(event.getTimeSlot());
        String message = switch (event.getType()) {
            case CREATED -> "[Confirmation] User " + event.getUserId()
                    + ": booking " + event.getBookingId()
                    + " confirmed for facility " + event.getFacilityId()
                    + " (" + slotText + ").";
            case CANCELLED -> "[Confirmation] User " + event.getUserId()
                    + ": booking " + event.getBookingId()
                    + " for facility " + event.getFacilityId()
                    + " (" + slotText + ") was cancelled and the slot is released.";
            case COMPLETED -> "[Confirmation] User " + event.getUserId()
                    + ": booking " + event.getBookingId()
                    + " for facility " + event.getFacilityId()
                    + " (" + slotText + ") is completed and the slot is released.";
        };
        confirmations.add(message);
        out.println(message);
    }

    public List<String> getConfirmations() {
        return List.copyOf(confirmations);
    }

    private String formatSlot(TimeSlot slot) {
        return slot.getStart().format(SLOT_FORMATTER)
                + " to "
                + slot.getEnd().format(SLOT_FORMATTER);
    }
}
