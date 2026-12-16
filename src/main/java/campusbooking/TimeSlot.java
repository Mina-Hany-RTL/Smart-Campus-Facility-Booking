package campusbooking;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/** Immutable half-open time interval [start, end) for scheduled blocks and bookings. */
public final class TimeSlot {
    private final LocalDateTime start;
    private final LocalDateTime end;

    public TimeSlot(LocalDateTime start, LocalDateTime end) {
        if (start == null) {
            throw new IllegalArgumentException("TimeSlot start must not be null.");
        }
        if (end == null) {
            throw new IllegalArgumentException("TimeSlot end must not be null.");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("TimeSlot end must be strictly after start.");
        }

        this.start = start;
        this.end = end;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    public boolean overlaps(TimeSlot other) {
        if (other == null) {
            throw new IllegalArgumentException("Other TimeSlot must not be null.");
        }
        return this.start.isBefore(other.end) && other.start.isBefore(this.end);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TimeSlot)) {
            return false;
        }
        TimeSlot other = (TimeSlot) o;
        return start.equals(other.start) && end.equals(other.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "[" + start + ", " + end + ")";
    }
}
