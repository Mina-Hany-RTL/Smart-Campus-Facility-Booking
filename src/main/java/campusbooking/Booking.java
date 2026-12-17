package campusbooking;

import java.util.Objects;

public final class Booking {
    private final String id;
    private final CampusUser user;
    private final Facility facility;
    private final TimeSlot timeSlot;
    private final int attendeeCount;
    private BookingState state;

    public Booking(String id, CampusUser user, Facility facility,
                   TimeSlot timeSlot, int attendeeCount) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Booking ID must not be null or blank.");
        }
        if (attendeeCount <= 0) {
            throw new IllegalArgumentException("Attendee count must be positive.");
        }
        this.id = id;
        this.user = Objects.requireNonNull(user, "user");
        this.facility = Objects.requireNonNull(facility, "facility");
        this.timeSlot = Objects.requireNonNull(timeSlot, "timeSlot");
        this.attendeeCount = attendeeCount;
        this.state = new ActiveState(this);
    }

    public String getId() {
        return id;
    }

    public CampusUser getUser() {
        return user;
    }

    public Facility getFacility() {
        return facility;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public int getAttendeeCount() {
        return attendeeCount;
    }

    public String getStatus() {
        return state.getStatus();
    }

    public boolean isActive() {
        return state.isActive();
    }

    public void cancel() {
        state.cancel();
    }

    public void complete() {
        state.complete();
    }

    void setState(BookingState next) {
        this.state = Objects.requireNonNull(next, "next");
    }

    @Override
    public String toString() {
        return "Booking{"+ "id='" + id + '\''+ ", attendeeCount=" + attendeeCount+ ", status=" + getStatus()+ '}';
    }
}