package il.ac.braude.parking.server.domain.observer;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.time.Instant;

/**
 * Immutable domain event published after a parking spot state transition succeeds.
 */
public record SpotEvent(
        String eventType,
        ParkingSpotDTO spot,
        String actorId,
        Instant occurredAt
) {
    public static SpotEvent of(String eventType, ParkingSpotDTO spot, String actorId) {
        return new SpotEvent(eventType, spot, actorId, Instant.now());
    }
}
