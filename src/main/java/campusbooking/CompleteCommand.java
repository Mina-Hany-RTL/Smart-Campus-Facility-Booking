package campusbooking;

import java.util.Objects;

/** Command that completes an active booking through the application facade. */
public final class CompleteCommand implements BookingCommand {
    private final CampusBookingFacade facade;
    private final String userId;
    private final String bookingId;

    public CompleteCommand(CampusBookingFacade facade, String userId, String bookingId) {
        this.facade = Objects.requireNonNull(facade, "facade");
        this.userId = userId;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        facade.complete(userId, bookingId);
    }
}
