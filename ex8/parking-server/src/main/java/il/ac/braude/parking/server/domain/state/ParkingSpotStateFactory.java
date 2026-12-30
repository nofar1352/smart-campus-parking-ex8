package il.ac.braude.parking.server.domain.state;

import il.ac.braude.parking.common.ParkingSpotDTO;

/**
 * Maps a persisted status string into its corresponding GoF State object.
 */
public final class ParkingSpotStateFactory {

    private static final ParkingSpotState AVAILABLE = new AvailableState();
    private static final ParkingSpotState RESERVED = new ReservedState();
    private static final ParkingSpotState MAINTENANCE = new MaintenanceState();

    private ParkingSpotStateFactory() {
    }

    public static ParkingSpotState fromStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Parking spot status cannot be null");
        }
        return switch (status.toUpperCase()) {
            case "AVAILABLE" -> AVAILABLE;
            case "RESERVED" -> RESERVED;
            case "MAINTENANCE" -> MAINTENANCE;
            default -> throw new IllegalArgumentException("Unknown parking spot status: " + status);
        };
    }

    public static ParkingSpotState fromSpot(ParkingSpotDTO spot) {
        return fromStatus(spot.status());
    }
}
