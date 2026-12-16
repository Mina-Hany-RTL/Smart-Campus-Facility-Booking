package campusbooking;

import java.time.LocalDateTime;
import java.util.Objects;

/** Immutable event describing a successful booking creation, cancellation, or completion. */
public final class BookingEvent {
    private final BookingEventType type;
    private final String bookingId;
    private final String userId;
    private final String facilityId;
    private final TimeSlot timeSlot;
    private final LocalDateTime occurredAt;

    public BookingEvent(BookingEventType type, String bookingId, String userId,
                        String facilityId, TimeSlot timeSlot) {
        this(type, bookingId, userId, facilityId, timeSlot, LocalDateTime.now());
    }

    public BookingEvent(BookingEventType type, String bookingId, String userId,
                        String facilityId, TimeSlot timeSlot, LocalDateTime occurredAt) {
        this.type = Objects.requireNonNull(type, "type");
        this.bookingId = requireNonBlank(bookingId, "bookingId");
        this.userId = requireNonBlank(userId, "userId");
        this.facilityId = requireNonBlank(facilityId, "facilityId");
        this.timeSlot = Objects.requireNonNull(timeSlot, "timeSlot");
        this.occurredAt = Objects.requireNonNull(occurredAt, "occurredAt");
    }

    public BookingEventType getType() {
        return type;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public String getFacilityId() {
        return facilityId;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String toString() {
        return "BookingEvent{"
                + "type=" + type
                + ", bookingId='" + bookingId + '\''
                + ", userId='" + userId + '\''
                + ", facilityId='" + facilityId + '\''
                + ", timeSlot=" + timeSlot
                + ", occurredAt=" + occurredAt
                + '}';
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value;
    }
}
