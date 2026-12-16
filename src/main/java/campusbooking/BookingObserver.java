package campusbooking;

/** Observer notified whenever a booking changes state successfully. */
public interface BookingObserver {
    void onBookingChanged(BookingEvent event);
}
