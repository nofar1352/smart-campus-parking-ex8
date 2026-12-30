package il.ac.braude.parking.server.domain;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.ParkingSpotRepository;
import il.ac.braude.parking.server.domain.state.ParkingSpotState;
import il.ac.braude.parking.server.domain.state.ParkingSpotStateFactory;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fast in-memory fake repository for isolated JUnit 5 unit testing (no MySQL, no network).
 */
public class FakeParkingSpotRepository implements ParkingSpotRepository {

    private final Map<String, ParkingSpotDTO> store = new ConcurrentHashMap<>();

    public FakeParkingSpotRepository() {
        seedDefaults();
    }

    public void seedDefaults() {
        store.clear();
        put(new ParkingSpotDTO("A-01", "ZONE_A", "AVAILABLE", null, 1));
        put(new ParkingSpotDTO("A-02", "ZONE_A", "AVAILABLE", null, 1));
        put(new ParkingSpotDTO("A-03", "ZONE_A", "MAINTENANCE", null, 1));
        put(new ParkingSpotDTO("EV-01", "ZONE_EV", "AVAILABLE", null, 1));
        put(new ParkingSpotDTO("EV-02", "ZONE_EV", "AVAILABLE", null, 1));
    }

    public void put(ParkingSpotDTO spot) {
        store.put(spot.spotId(), spot);
    }

    public int countActiveReservations(String studentId) {
        return (int) store.values().stream()
                .filter(s -> "RESERVED".equals(s.status()) && studentId.equals(s.reservedBy()))
                .count();
    }

    @Override
    public List<ParkingSpotDTO> findByZone(String zoneName) {
        return store.values().stream()
                .filter(s -> s.zoneName().equalsIgnoreCase(zoneName))
                .sorted(Comparator.comparing(ParkingSpotDTO::spotId))
                .toList();
    }

    @Override
    public Optional<ParkingSpotDTO> findById(String spotId) {
        return Optional.ofNullable(store.get(spotId));
    }

    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) {
        ParkingSpotDTO[] updated = new ParkingSpotDTO[1];
        store.computeIfPresent(spotId, (id, current) -> {
            ParkingSpotState state = ParkingSpotStateFactory.fromSpot(current);
            if (!state.canReserve() || current.version() != expectedVersion) {
                return current;
            }
            updated[0] = state.reserve(current, studentId);
            return updated[0];
        });
        return Optional.ofNullable(updated[0]);
    }

    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) {
        ParkingSpotDTO[] updated = new ParkingSpotDTO[1];
        store.computeIfPresent(spotId, (id, current) -> {
            ParkingSpotState state = ParkingSpotStateFactory.fromSpot(current);
            if (!"RESERVED".equals(state.name()) || !studentId.equals(current.reservedBy())) {
                return current;
            }
            updated[0] = state.release(current, studentId);
            return updated[0];
        });
        return Optional.ofNullable(updated[0]);
    }

    @Override
    public void resetAllSpotsForTesting() {
        seedDefaults();
    }
}
