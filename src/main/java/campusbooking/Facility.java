package campusbooking;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Immutable campus facility with capacity and sorted 30-minute scheduled blocks. */
public final class Facility {
    private static final Duration SCHEDULE_BLOCK_DURATION = Duration.ofMinutes(30);

    private final String id;
    private final String type;
    private final int capacity;
    private final List<TimeSlot> scheduledBlocks;

    public Facility(String id, String type, int capacity, List<TimeSlot> scheduledBlocks) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Facility ID must not be null or blank.");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Facility type must not be null or blank.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Facility capacity must be positive.");
        }
        if (scheduledBlocks == null) {
            throw new IllegalArgumentException("Scheduled blocks list must not be null.");
        }

        List<TimeSlot> copiedBlocks = new ArrayList<>(scheduledBlocks.size());
        for (TimeSlot block : scheduledBlocks) {
            if (block == null) {
                throw new IllegalArgumentException("Scheduled blocks must not contain null entries.");
            }
            if (!SCHEDULE_BLOCK_DURATION.equals(block.duration())) {
                throw new IllegalArgumentException(
                        "Each scheduled block must be exactly 30 minutes, but found " + block.duration() + ".");
            }
            copiedBlocks.add(block);
        }

        copiedBlocks.sort(Comparator.comparing(TimeSlot::getStart).thenComparing(TimeSlot::getEnd));

        for (int i = 1; i < copiedBlocks.size(); i++) {
            TimeSlot previous = copiedBlocks.get(i - 1);
            TimeSlot current = copiedBlocks.get(i);
            if (previous.equals(current)) {
                throw new IllegalArgumentException("Scheduled blocks must not contain duplicates: " + current);
            }
            if (previous.overlaps(current)) {
                throw new IllegalArgumentException(
                        "Scheduled blocks must not overlap: " + previous + " and " + current);
            }
        }

        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.scheduledBlocks = Collections.unmodifiableList(copiedBlocks);
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getScheduledBlocks() {
        return scheduledBlocks;
    }

    public boolean fits(int attendeeCount) {
        return attendeeCount >= 1 && attendeeCount <= capacity;
    }

    public boolean supports(TimeSlot slot) {
        if (slot == null) {
            return false;
        }

        LocalDateTime expectedStart = slot.getStart();
        LocalDateTime targetEnd = slot.getEnd();

        for (TimeSlot block : scheduledBlocks) {
            if (block.getStart().isBefore(expectedStart)) {
                continue;
            }
            if (!block.getStart().equals(expectedStart)) {
                return false;
            }
            expectedStart = block.getEnd();
            if (expectedStart.equals(targetEnd)) {
                return true;
            }
            if (expectedStart.isAfter(targetEnd)) {
                return false;
            }
        }

        return false;
    }

    @Override
    public String toString() {
        return "Facility{id='" + id + "', type='" + type + "', capacity=" + capacity
                + ", scheduledBlocks=" + scheduledBlocks.size() + "}";
    }
}
