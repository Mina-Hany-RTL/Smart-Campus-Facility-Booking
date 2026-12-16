package campusbooking;

/** Immutable campus user with an assigned category and duration policy. */
public final class CampusUser {
    private final String id;
    private final String name;
    private final UserCategory category;
    private final BookingPolicy policy;

    public CampusUser(String id, String name, UserCategory category, BookingPolicy policy) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name must not be null or blank.");
        }
        if (category == null) {
            throw new IllegalArgumentException("User category must not be null.");
        }
        if (policy == null) {
            throw new IllegalArgumentException("Booking policy must not be null.");
        }

        this.id = id;
        this.name = name;
        this.category = category;
        this.policy = policy;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UserCategory getCategory() {
        return category;
    }

    public BookingPolicy getPolicy() {
        return policy;
    }

    @Override
    public String toString() {
        return "CampusUser{id='" + id + "', name='" + name + "', category=" + category + "}";
    }
}
