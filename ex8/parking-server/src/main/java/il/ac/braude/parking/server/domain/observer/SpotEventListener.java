package il.ac.braude.parking.server.domain.observer;

/**
 * GoF Observer Pattern: subscriber interface notified of domain events post-commit.
 */
@FunctionalInterface
public interface SpotEventListener {
    void onSpotEvent(SpotEvent event);
}
