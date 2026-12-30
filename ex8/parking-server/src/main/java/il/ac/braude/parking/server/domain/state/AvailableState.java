package il.ac.braude.parking.server.domain.state;

import il.ac.braude.parking.common.ParkingSpotDTO;

/**
 * State representing an AVAILABLE parking spot.
 */
public class AvailableState implements ParkingSpotState {

    @Override
    public String name() {
        return "AVAILABLE";
    }

    @Override
    public boolean canReserve() {
        return true;
    }

    @Override
    public ParkingSpotDTO reserve(ParkingSpotDTO current, String studentId) {
        return new ParkingSpotDTO(
                current.spotId(),
                current.zoneName(),
                "RESERVED",
                studentId,
                current.version() + 1
        );
    }

    @Override
    public ParkingSpotDTO release(ParkingSpotDTO current, String studentId) {
        throw new IllegalStateException("Spot " + current.spotId() + " is already AVAILABLE and cannot be released");
    }

    @Override
    public ParkingSpotDTO markMaintenance(ParkingSpotDTO current) {
        return new ParkingSpotDTO(current.spotId(), current.zoneName(), "MAINTENANCE", null, current.version() + 1);
    }

    @Override
    public ParkingSpotDTO restoreAvailable(ParkingSpotDTO current) {
        return current;
    }
}
