package campusbooking;

import java.time.Duration;

/** Duration policy enforcing the 60-minute inclusive limit for students. */
public final class StudentPolicy implements BookingPolicy {
    private static final Duration MAX_DURATION = Duration.ofMinutes(60);

    public StudentPolicy() {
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
                    "Student booking duration cannot exceed " + MAX_DURATION.toMinutes() + " minutes.");
        }
    }
}
