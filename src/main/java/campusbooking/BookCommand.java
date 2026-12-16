package campusbooking;

import java.util.Objects;

/** Command that creates a facility booking through the application facade. */
public final class BookCommand implements BookingCommand {
    private final CampusBookingFacade facade;
    private final String userId;
    private final String facilityId;
    private final TimeSlot slot;
    private final int attendeeCount;

    public BookCommand(CampusBookingFacade facade, String userId, String facilityId,
                       TimeSlot slot, int attendeeCount) {
        this.facade = Objects.requireNonNull(facade, "facade");
        this.userId = userId;
        this.facilityId = facilityId;
        this.slot = slot;
        this.attendeeCount = attendeeCount;
    }

    @Override
    public void execute() {
        facade.book(userId, facilityId, slot, attendeeCount);
    }
}
