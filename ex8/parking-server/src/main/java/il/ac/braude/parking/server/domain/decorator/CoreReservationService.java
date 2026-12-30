package il.ac.braude.parking.server.domain.decorator;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.ParkingSpotRepository;
import il.ac.braude.parking.server.domain.state.ParkingSpotState;
import il.ac.braude.parking.server.domain.state.ParkingSpotStateFactory;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

/**
 * Core component using Constructor Dependency Injection (DIP) and GoF State validation.
 */
public class CoreReservationService implements ReservationService {

    private final ParkingSpotRepository repository;

    public CoreReservationService(ParkingSpotRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException {
        Optional<ParkingSpotDTO> currentOpt = repository.findById(spotId);
        if (currentOpt.isEmpty()) {
            return Optional.empty();
        }
        ParkingSpotDTO current = currentOpt.get();
        ParkingSpotState state = ParkingSpotStateFactory.fromSpot(current);
        if (!state.canReserve() || current.version() != expectedVersion) {
            return Optional.empty();
        }
        return repository.reserveSpot(spotId, studentId, expectedVersion);
    }

    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException {
        return repository.releaseSpot(spotId, studentId);
    }
}
