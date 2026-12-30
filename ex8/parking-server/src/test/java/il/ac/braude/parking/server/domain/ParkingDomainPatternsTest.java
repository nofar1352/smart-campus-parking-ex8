package il.ac.braude.parking.server.domain;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.domain.decorator.AuditLogReservationDecorator;
import il.ac.braude.parking.server.domain.decorator.CoreReservationService;
import il.ac.braude.parking.server.domain.decorator.QuotaValidationDecorator;
import il.ac.braude.parking.server.domain.decorator.ReservationService;
import il.ac.braude.parking.server.domain.state.AvailableState;
import il.ac.braude.parking.server.domain.state.MaintenanceState;
import il.ac.braude.parking.server.domain.state.ReservedState;
import il.ac.braude.parking.server.domain.strategy.EvChargingStrategy;
import il.ac.braude.parking.server.domain.strategy.PeakHoursPricingStrategy;
import il.ac.braude.parking.server.domain.strategy.StandardZoneStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ParkingDomainPatternsTest {

    private FakeParkingSpotRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeParkingSpotRepository();
    }

    @Test
    @Order(1)
    void test01_stateTransitionsEnforceLifecycleRules() {
        ParkingSpotDTO available = new ParkingSpotDTO("A-01", "ZONE_A", "AVAILABLE", null, 1);
        ParkingSpotDTO reserved = new AvailableState().reserve(available, "S-1001");
        assertEquals("RESERVED", reserved.status());
        assertEquals("S-1001", reserved.reservedBy());
        assertEquals(2, reserved.version());

        assertThrows(IllegalStateException.class, () -> new ReservedState().release(reserved, "S-9999"));

        ParkingSpotDTO released = new ReservedState().release(reserved, "S-1001");
        assertEquals("AVAILABLE", released.status());
        assertNull(released.reservedBy());
        assertEquals(3, released.version());

        ParkingSpotDTO maint = new ParkingSpotDTO("A-03", "ZONE_A", "MAINTENANCE", null, 1);
        assertThrows(IllegalStateException.class, () -> new MaintenanceState().reserve(maint, "S-1001"));
    }

    @Test
    @Order(2)
    void test02_strategySelectionAndPeakPricing() {
        List<ParkingSpotDTO> spots = List.of(
                new ParkingSpotDTO("A-03", "ZONE_A", "MAINTENANCE", null, 1),
                new ParkingSpotDTO("A-02", "ZONE_A", "AVAILABLE", null, 1),
                new ParkingSpotDTO("A-01", "ZONE_A", "AVAILABLE", null, 1),
                new ParkingSpotDTO("EV-01", "ZONE_EV", "AVAILABLE", null, 1)
        );

        Optional<ParkingSpotDTO> std = new StandardZoneStrategy().selectSpot(spots, "ZONE_A");
        assertTrue(std.isPresent());
        assertEquals("A-01", std.get().spotId());

        Optional<ParkingSpotDTO> ev = new EvChargingStrategy().selectSpot(spots, "ZONE_EV");
        assertTrue(ev.isPresent());
        assertEquals("EV-01", ev.get().spotId());

        PeakHoursPricingStrategy pricing = new PeakHoursPricingStrategy();
        assertEquals(7.5, pricing.calculateHourlyRate(spots.get(2), LocalTime.of(9, 0)), 0.001);
        assertEquals(5.0, pricing.calculateHourlyRate(spots.get(2), LocalTime.of(14, 0)), 0.001);
        assertEquals(12.0, pricing.calculateHourlyRate(spots.get(3), LocalTime.of(8, 0)), 0.001);
        assertEquals(8.0, pricing.calculateHourlyRate(spots.get(3), LocalTime.of(12, 0)), 0.001);
    }

    @Test
    @Order(3)
    void test03_auditLogDecoratorRecordsOkAndConflict() throws Exception {
        CoreReservationService core = new CoreReservationService(fakeRepo);
        AuditLogReservationDecorator audit = new AuditLogReservationDecorator(core);

        assertTrue(audit.reserveSpot("A-01", "S-1001", 1).isPresent());
        assertTrue(audit.reserveSpot("A-01", "S-2002", 1).isEmpty());

        List<String> log = audit.getAuditLog();
        assertEquals(2, log.size());
        assertEquals("RESERVE_OK:A-01:S-1001", log.get(0));
        assertEquals("RESERVE_CONFLICT:A-01:S-2002", log.get(1));
    }

    @Test
    @Order(4)
    void test04_quotaDecoratorBlocksBeforeAuditAndRepository() throws Exception {
        CoreReservationService core = new CoreReservationService(fakeRepo);
        AuditLogReservationDecorator audit = new AuditLogReservationDecorator(core);
        ReservationService service = new QuotaValidationDecorator(audit, 1, fakeRepo::countActiveReservations);

        assertTrue(service.reserveSpot("A-01", "S-1001", 1).isPresent());
        assertTrue(service.reserveSpot("A-02", "S-1001", 1).isEmpty());

        assertEquals(1, audit.getAuditLog().size(), "Quota decorator must short-circuit BEFORE calling AuditLog!");
        assertEquals("AVAILABLE", fakeRepo.findById("A-02").orElseThrow().status());
    }

    @Test
    @Order(5)
    void test05_maintenanceSpotAndQuotaReleaseRecovery() throws Exception {
        CoreReservationService core = new CoreReservationService(fakeRepo);
        AuditLogReservationDecorator audit = new AuditLogReservationDecorator(core);
        ReservationService service = new QuotaValidationDecorator(audit, 1, fakeRepo::countActiveReservations);

        ParkingSpotDTO maintenanceBefore = fakeRepo.findById("A-03").orElseThrow();

        assertEquals("MAINTENANCE", maintenanceBefore.status());
        assertTrue(service.reserveSpot("A-03", "S-1001", 1).isEmpty());
        assertEquals(maintenanceBefore, fakeRepo.findById("A-03").orElseThrow());

        assertTrue(service.reserveSpot("A-01", "S-1001", 1).isPresent());
        assertEquals(1, fakeRepo.countActiveReservations("S-1001"));

        assertTrue(service.reserveSpot("EV-01", "S-1001", 1).isEmpty());

        assertTrue(service.releaseSpot("A-01", "S-1001").isPresent());
        assertEquals(0, fakeRepo.countActiveReservations("S-1001"));

        ParkingSpotDTO ev = service.reserveSpot("EV-01", "S-1001", 1).orElseThrow();

        assertEquals("RESERVED", ev.status());
        assertEquals("S-1001", ev.reservedBy());
        assertEquals(2, ev.version());
        assertEquals(1, fakeRepo.countActiveReservations("S-1001"));
    }

    @Test
    @Order(6)
    void test06_observerPublisherNotifiesSubscribedListeners() {
        il.ac.braude.parking.server.domain.observer.SpotEventPublisher publisher =
                new il.ac.braude.parking.server.domain.observer.SpotEventPublisher();
        il.ac.braude.parking.server.domain.observer.AuditSpotObserver auditObserver =
                new il.ac.braude.parking.server.domain.observer.AuditSpotObserver();
        publisher.subscribe(auditObserver);

        ParkingSpotDTO updated = new ParkingSpotDTO("A-01", "ZONE_A", "RESERVED", "S-1001", 2);
        publisher.publish(il.ac.braude.parking.server.domain.observer.SpotEvent.of("SPOT_RESERVED", updated, "S-1001"));

        assertEquals(1, auditObserver.getEntries().size());
        assertEquals("SPOT_RESERVED:A-01:S-1001", auditObserver.getEntries().get(0));
    }
}
