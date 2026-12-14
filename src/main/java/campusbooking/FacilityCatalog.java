package campusbooking;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds the facilities supplied when the application starts. */
public final class FacilityCatalog {
    private final Map<String, Facility> facilitiesById = new LinkedHashMap<>();

    public FacilityCatalog(List<Facility> seedFacilities) {
        if (seedFacilities == null) {
            throw new IllegalArgumentException("Seed facilities are required.");
        }
        for (Facility facility : seedFacilities) {
            if (facility == null) {
                throw new IllegalArgumentException("A seed facility cannot be null.");
            }
            if (facilitiesById.putIfAbsent(facility.getId(), facility) != null) {
                throw new IllegalArgumentException("Duplicate facility ID: " + facility.getId());
            }
        }
    }

    List<Facility> listFacilities() {
        return List.copyOf(facilitiesById.values());
    }

    Facility requireFacility(String facilityId) {
        Facility facility = facilitiesById.get(facilityId);
        if (facility == null) {
            throw new IllegalArgumentException("Unknown facility ID: " + facilityId);
        }
        return facility;
    }
}
