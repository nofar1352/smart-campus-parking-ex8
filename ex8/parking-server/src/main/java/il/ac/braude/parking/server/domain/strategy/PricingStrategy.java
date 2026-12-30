package il.ac.braude.parking.server.domain.strategy;

import il.ac.braude.parking.common.ParkingSpotDTO;

import java.time.LocalTime;

/**
 * GoF Strategy Pattern: calculates hourly reservation fee without modifying core reservation code.
 */
public interface PricingStrategy {

    double calculateHourlyRate(ParkingSpotDTO spot, LocalTime requestTime);
}
