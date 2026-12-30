package il.ac.braude.parking.server.domain.decorator;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Core reservation service interface wrapped dynamically by GoF Decorators.
 */
public interface ReservationService {

    Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException;

    Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException;
}
