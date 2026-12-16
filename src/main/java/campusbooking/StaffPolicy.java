package campusbooking;

import java.time.Duration;

/** Duration policy enforcing the 120-minute inclusive limit for staff. */
public final class StaffPolicy implements BookingPolicy {
    private static final Duration MAX_DURATION = Duration.ofMinutes(120);

    public StaffPolicy() {
    }

    @Override
    public void validateDuration(Duration duration) {
        if (duration == null) {
            throw new IllegalArgumentException("Booking duration must not be null.");
        }
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Booking duration must be positive.");
        }
        if (duration.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException(
                    "Staff booking duration cannot exceed " + MAX_DURATION.toMinutes() + " minutes.");
        }
    }
}
