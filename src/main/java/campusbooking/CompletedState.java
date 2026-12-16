package campusbooking;

public final class CompletedState implements BookingState {
    private final Booking booking;

    public CompletedState(Booking booking) {
        this.booking = booking;
    }

    @Override
    public void cancel() {
        throw new IllegalStateException( "Booking " + booking.getId() + " is already completed and cannot be cancelled.");
    }

    @Override
    public void complete() {
        throw new IllegalStateException( "Booking " + booking.getId() + " is already completed.");
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public String getStatus() {
        return "COMPLETED";
    }
}