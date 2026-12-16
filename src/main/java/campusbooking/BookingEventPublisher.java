package campusbooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Subject that manages booking observers and broadcasts booking events. */
public final class BookingEventPublisher {
    private final List<BookingObserver> subscribers = new ArrayList<>();

    public BookingEventPublisher() {
    }

    public void subscribe(BookingObserver observer) {
        Objects.requireNonNull(observer, "observer");
        if (!subscribers.contains(observer)) {
            subscribers.add(observer);
        }
    }

    public void unsubscribe(BookingObserver observer) {
        Objects.requireNonNull(observer, "observer");
        subscribers.remove(observer);
    }

    public void publish(BookingEvent event) {
        Objects.requireNonNull(event, "event");
        for (BookingObserver observer : List.copyOf(subscribers)) {
            observer.onBookingChanged(event);
        }
    }

    public List<BookingObserver> getSubscribers() {
        return List.copyOf(subscribers);
    }
}
