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

        this.id = id;
        this.user = user ;
        this.facility = facility;
        this.timeSlot = timeSlot;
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
        this.state = next;
    }

    @Override
    public String toString() {
        return "Booking{"+ "id='" + id + '\''+ ", attendeeCount=" + attendeeCount+ ", status=" + getStatus()+ '}';
    }
}