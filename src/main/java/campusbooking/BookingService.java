package campusbooking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Coordinates booking rules, history, availability, and event publication. */
public final class BookingService {
    private final UserRegistry users;
    private final FacilityCatalog facilities;
    private final BookingEventPublisher publisher;
    private final Map<String, Booking> bookingsById = new LinkedHashMap<>();
    private long nextBookingNumber = 1;

    public BookingService(UserRegistry users, FacilityCatalog facilities,
                          BookingEventPublisher publisher) {
        this.users = Objects.requireNonNull(users, "users");
        this.facilities = Objects.requireNonNull(facilities, "facilities");
        this.publisher = Objects.requireNonNull(publisher, "publisher");
    }

    public List<TimeSlot> viewFreeSlots(String facilityId) {
        Facility facility = facilities.requireFacility(facilityId);
        return facility.getScheduledBlocks().stream()
                .filter(slot -> !hasConflict(facility.getId(), slot))
                .toList();
    }

    public List<Booking> listUserBookings(String userId) {
        CampusUser user = users.requireUser(userId);
        return bookingsById.values().stream()
                .filter(booking -> booking.getUser().getId().equals(user.getId()))
                .toList();
    }

    public Booking book(String userId, String facilityId, TimeSlot slot, int attendeeCount) {
        CampusUser user = users.requireUser(userId);
        Facility facility = facilities.requireFacility(facilityId);
        if (slot == null) {
            throw new IllegalArgumentException("A booking time slot is required.");
        }
        if (!facility.supports(slot)) {
            throw new IllegalArgumentException("Requested time must cover consecutive scheduled "
                    + "blocks for facility " + facilityId + ".");
        }
        if (!facility.fits(attendeeCount)) {
            throw new IllegalArgumentException("Attendee count must be between 1 and "
                    + facility.getCapacity() + " for facility " + facilityId + ".");
        }
        user.getPolicy().validateDuration(slot.duration());
        if (hasConflict(facility.getId(), slot)) {
            throw new IllegalArgumentException("Requested time overlaps an active booking for "
                    + "facility " + facilityId + ".");
        }

        Booking booking = new Booking("B" + nextBookingNumber, user, facility, slot, attendeeCount);
        bookingsById.put(booking.getId(), booking);
        nextBookingNumber++;
        publish(BookingEventType.CREATED, booking);
        return booking;
    }

    public void cancel(String userId, String bookingId) {
        Booking booking = requireOwnedBooking(userId, bookingId);
        booking.cancel();
        publish(BookingEventType.CANCELLED, booking);
    }

    public void complete(String userId, String bookingId) {
        Booking booking = requireOwnedBooking(userId, bookingId);
        booking.complete();
        publish(BookingEventType.COMPLETED, booking);
    }

    private boolean hasConflict(String facilityId, TimeSlot requestedSlot) {
        return bookingsById.values().stream()
                .filter(Booking::isActive)
                .filter(booking -> booking.getFacility().getId().equals(facilityId))
                .anyMatch(booking -> booking.getTimeSlot().overlaps(requestedSlot));
    }

    private Booking requireOwnedBooking(String userId, String bookingId) {
        CampusUser user = users.requireUser(userId);
        Booking booking = bookingsById.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Unknown booking ID: " + bookingId);
        }
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Booking " + bookingId + " belongs to another user.");
        }
        return booking;
    }

    private void publish(BookingEventType type, Booking booking) {
        publisher.publish(new BookingEvent(type, booking.getId(), booking.getUser().getId(),
                booking.getFacility().getId(), booking.getTimeSlot()));
    }
}
