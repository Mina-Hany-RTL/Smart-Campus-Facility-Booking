package campusbooking;

import java.util.List;
import java.util.Objects;

/** Provides the console and booking commands with one application entry point. */
public final class CampusBookingFacade {
    private final UserRegistry users;
    private final FacilityCatalog facilities;
    private final BookingService bookings;

    public CampusBookingFacade(UserRegistry users, FacilityCatalog facilities,
                               BookingService bookings) {
        this.users = Objects.requireNonNull(users, "users");
        this.facilities = Objects.requireNonNull(facilities, "facilities");
        this.bookings = Objects.requireNonNull(bookings, "bookings");
    }

    public CampusUser registerUser(String userId, String name, UserCategory category) {
        return users.register(userId, name, category);
    }

    public List<Facility> browseFacilities() {
        return facilities.listFacilities();
    }

    public List<TimeSlot> viewFreeSlots(String facilityId) {
        return bookings.viewFreeSlots(facilityId);
    }

    public List<Booking> listUserBookings(String userId) {
        return bookings.listUserBookings(userId);
    }

    public Booking book(String userId, String facilityId, TimeSlot slot, int attendeeCount) {
        return bookings.book(userId, facilityId, slot, attendeeCount);
    }

    public void cancel(String userId, String bookingId) {
        bookings.cancel(userId, bookingId);
    }

    public void complete(String userId, String bookingId) {
        bookings.complete(userId, bookingId);
    }
}
