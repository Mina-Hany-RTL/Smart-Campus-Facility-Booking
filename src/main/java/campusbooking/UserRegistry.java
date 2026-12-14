package campusbooking;

import java.util.LinkedHashMap;
import java.util.Map;

/** Registers campus users and assigns their booking policies. */
public final class UserRegistry {
    private final Map<String, CampusUser> usersById = new LinkedHashMap<>();

    public UserRegistry() {
    }

    CampusUser register(String userId, String name, UserCategory category) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name must not be blank.");
        }
        if (category == null) {
            throw new IllegalArgumentException("User category is required.");
        }
        if (usersById.containsKey(userId)) {
            throw new IllegalArgumentException("User ID already registered: " + userId);
        }

        BookingPolicy policy = switch (category) {
            case STUDENT -> new StudentPolicy();
            case STAFF -> new StaffPolicy();
        };
        CampusUser user = new CampusUser(userId, name, category, policy);
        usersById.put(userId, user);
        return user;
    }

    CampusUser requireUser(String userId) {
        CampusUser user = usersById.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Unknown user ID: " + userId);
        }
        return user;
    }
}
