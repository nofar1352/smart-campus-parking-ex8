package il.ac.braude.parking.server.domain.decorator;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * GoF Decorator: enforces per-student active reservation quota BEFORE delegating downstream.
 */
public class QuotaValidationDecorator implements ReservationService {

    private final ReservationService delegate;
    private final int maxActivePerStudent;
    private final ToIntFunction<String> activeCountProvider;

    public QuotaValidationDecorator(
            ReservationService delegate,
            int maxActivePerStudent,
            ToIntFunction<String> activeCountProvider) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
        this.maxActivePerStudent = maxActivePerStudent;
        this.activeCountProvider = Objects.requireNonNull(activeCountProvider, "activeCountProvider must not be null");
    }

    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException {
        if (activeCountProvider.applyAsInt(studentId) >= maxActivePerStudent) {
            return Optional.empty();
        }

        return delegate.reserveSpot(spotId, studentId, expectedVersion);
    }

    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException {
        return delegate.releaseSpot(spotId, studentId);
    }
}
