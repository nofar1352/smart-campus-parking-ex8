package il.ac.braude.parking.server.domain.strategy;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.domain.state.ParkingSpotStateFactory;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Allocates the first available spot in the requested zone (sorted by spotId).
 */
public class StandardZoneStrategy implements AllocationStrategy {

    @Override
    public String policyName() {
        return "STANDARD_ZONE";
    }

    @Override
    public Optional<ParkingSpotDTO> selectSpot(List<ParkingSpotDTO> availableSpots, String requestedZone) {
        return availableSpots.stream()
                .filter(s -> s.zoneName().equalsIgnoreCase(requestedZone))
                .filter(s -> ParkingSpotStateFactory.fromSpot(s).canReserve())
                .sorted(Comparator.comparing(ParkingSpotDTO::spotId))
                .findFirst();
    }
}
