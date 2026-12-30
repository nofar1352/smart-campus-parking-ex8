package il.ac.braude.parking.server.domain.state;

import il.ac.braude.parking.common.ParkingSpotDTO;

/**
 * State representing a spot under MAINTENANCE (cannot be reserved or released).
 */
public class MaintenanceState implements ParkingSpotState {

    @Override
    public String name() {
        return "MAINTENANCE";
    }

    @Override
    public boolean canReserve() {
        return false;
    }

    @Override
    public ParkingSpotDTO reserve(ParkingSpotDTO current, String studentId) {
        throw new IllegalStateException("Spot " + current.spotId() + " is under MAINTENANCE");
    }

    @Override
    public ParkingSpotDTO release(ParkingSpotDTO current, String studentId) {
        throw new IllegalStateException("Spot " + current.spotId() + " is under MAINTENANCE");
    }

    @Override
    public ParkingSpotDTO markMaintenance(ParkingSpotDTO current) {
        return current;
    }

    @Override
    public ParkingSpotDTO restoreAvailable(ParkingSpotDTO current) {
        return new ParkingSpotDTO(current.spotId(), current.zoneName(), "AVAILABLE", null, current.version() + 1);
    }
}
