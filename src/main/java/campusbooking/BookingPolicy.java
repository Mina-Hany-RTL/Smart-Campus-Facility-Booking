package campusbooking;

import java.time.Duration;

/** Strategy interface for validating booking duration limits by user category. */
public interface BookingPolicy {
    void validateDuration(Duration duration);
}
