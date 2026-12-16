package campusbooking;

import java.util.Objects;

/** Command that cancels an existing booking through the application facade. */
public final class CancelCommand implements BookingCommand {
    private final CampusBookingFacade facade;
    private final String userId;
    private final String bookingId;

    public CancelCommand(CampusBookingFacade facade, String userId, String bookingId) {
        this.facade = Objects.requireNonNull(facade, "facade");
        this.userId = userId;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        facade.cancel(userId, bookingId);
    }
}
