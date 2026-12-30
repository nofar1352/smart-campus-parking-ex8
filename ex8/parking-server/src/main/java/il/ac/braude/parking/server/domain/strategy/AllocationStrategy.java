package il.ac.braude.parking.server.domain.strategy;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.util.List;
import java.util.Optional;

/**
 * GoF Strategy Pattern: encapsulates spot selection policy (Open-Closed Principle).
 */
public interface AllocationStrategy {

    String policyName();

    Optional<ParkingSpotDTO> selectSpot(List<ParkingSpotDTO> availableSpots, String requestedZone);
}
