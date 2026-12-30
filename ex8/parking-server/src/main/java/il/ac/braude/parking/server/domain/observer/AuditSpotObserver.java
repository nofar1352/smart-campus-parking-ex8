package il.ac.braude.parking.server.domain.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete GoF Observer: records formatted domain events for auditing or analytics.
 */
public class AuditSpotObserver implements SpotEventListener {

    private final List<String> entries = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void onSpotEvent(SpotEvent event) {
        entries.add(event.eventType() + ":" + event.spot().spotId() + ":" + event.actorId());
    }

    public List<String> getEntries() {
        synchronized (entries) {
            return List.copyOf(entries);
        }
    }
}
