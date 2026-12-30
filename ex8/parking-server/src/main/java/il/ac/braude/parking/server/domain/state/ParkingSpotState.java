package il.ac.braude.parking.server.domain.state;

import il.ac.braude.parking.common.ParkingSpotDTO;

/**
 * GoF State Pattern: encapsulates parking spot lifecycle rules without if/else string checks.
 */
public interface ParkingSpotState {

    String name();

    boolean canReserve();

    ParkingSpotDTO reserve(ParkingSpotDTO current, String studentId);

    ParkingSpotDTO release(ParkingSpotDTO current, String studentId);

    ParkingSpotDTO markMaintenance(ParkingSpotDTO current);

    ParkingSpotDTO restoreAvailable(ParkingSpotDTO current);
}
