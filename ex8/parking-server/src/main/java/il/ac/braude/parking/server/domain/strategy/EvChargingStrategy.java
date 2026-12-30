package il.ac.braude.parking.server.domain.strategy;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.domain.state.ParkingSpotStateFactory;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Prioritizes EV-capable spots (zone ZONE_EV or spotId starting with "EV-").
 */
public class EvChargingStrategy implements AllocationStrategy {

    @Override
    public String policyName() {
        return "EV_CHARGING";
    }

    @Override
    public Optional<ParkingSpotDTO> selectSpot(List<ParkingSpotDTO> availableSpots, String requestedZone) {
        return availableSpots.stream()
                .filter(s -> ParkingSpotStateFactory.fromSpot(s).canReserve())
                .filter(s -> "ZONE_EV".equalsIgnoreCase(s.zoneName()) || s.spotId().startsWith("EV-"))
                .min(Comparator.comparing(ParkingSpotDTO::spotId));
    }
}
