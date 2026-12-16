package campusbooking;

public final class CancelledState implements BookingState {
    private final Booking booking;

    public CancelledState(Booking booking) {
        this.booking = booking;
    }

    @Override
    public void cancel() {
        throw new IllegalStateException( "Booking " + booking.getId() + " is already cancelled.");
    }

    @Override
    public void complete() {
        throw new IllegalStateException("Booking " + booking.getId() + " is cancelled and cannot be completed.");
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public String getStatus() {
        return "CANCELLED";
    }
}