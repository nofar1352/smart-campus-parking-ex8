package il.ac.braude.parking.server.domain.decorator;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * GoF Decorator: records structured audit events without modifying CoreReservationService.
 */
public class AuditLogReservationDecorator implements ReservationService {

    private final ReservationService delegate;
    private final List<String> auditLog = Collections.synchronizedList(new ArrayList<>());

    public AuditLogReservationDecorator(ReservationService delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException {
        Optional<ParkingSpotDTO> result = delegate.reserveSpot(spotId, studentId, expectedVersion);

        if (result.isPresent()) {
            auditLog.add("RESERVE_OK:" + spotId + ":" + studentId);
        } else {
            auditLog.add("RESERVE_CONFLICT:" + spotId + ":" + studentId);
        }

        return result;
    }

    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException {
        Optional<ParkingSpotDTO> result = delegate.releaseSpot(spotId, studentId);
        if (result.isPresent()) {
            auditLog.add("RELEASE_OK:" + spotId + ":" + studentId);
        } else {
            auditLog.add("RELEASE_DENIED:" + spotId + ":" + studentId);
        }
        return result;
    }

    public List<String> getAuditLog() {
        synchronized (auditLog) {
            return List.copyOf(auditLog);
        }
    }
}
