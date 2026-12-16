package campusbooking;

public final class ActiveState implements BookingState {
    private final Booking booking;

    public ActiveState(Booking booking) {
        this.booking = booking;
    }

    @Override
    public void cancel() {
        booking.setState(new CancelledState(booking));
    }

    @Override
    public void complete() {
        booking.setState(new CompletedState(booking));
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public String getStatus() {
        return "ACTIVE";
    }
}