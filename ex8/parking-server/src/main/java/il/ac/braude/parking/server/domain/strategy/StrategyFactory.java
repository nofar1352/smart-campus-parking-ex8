package il.ac.braude.parking.server.domain.strategy;

import java.util.Map;

/**
 * Simple Factory / Registry for resolving AllocationStrategy implementations by policy key (OCP).
 */
public final class StrategyFactory {

    private static final Map<String, AllocationStrategy> STRATEGIES = Map.of(
            "STANDARD_ZONE", new StandardZoneStrategy(),
            "EV_CHARGING", new EvChargingStrategy()
    );

    private StrategyFactory() {
    }

    public static AllocationStrategy byPolicyName(String policyName) {
        if (policyName == null) {
            return STRATEGIES.get("STANDARD_ZONE");
        }
        AllocationStrategy strategy = STRATEGIES.get(policyName.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown allocation policy: " + policyName);
        }
        return strategy;
    }
}
