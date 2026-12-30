Smart Campus Parking - Exercise 8 Submission
Team Details
- Student 1: [Nofar Anger] | [ID]
- Student 2: [Ofir Haviv] | [ID]
- GitHub Repository: [Repository URL]
- Course: 61756 - Software Engineering Methods, Braude College of Engineering, Karmiel
  Objective
  Refactor the existing Smart Campus Parking system using GoF design patterns,
  Constructor Dependency Injection (DI), and isolated JUnit 5 tests without MySQL.
  Project Structure
- braude-ocsf-plus - Client-server communication framework.
- parking-common - Shared DTOs and message types.
- parking-server - Business logic, design patterns, and JPA persistence.
- parking-client - Client services and JavaFX user interface.
- sql - Database schema.
  Implemented Design Patterns
  Pattern	Implementation
  State	AvailableState and ReservedState
  Strategy & Factory	StandardZoneStrategy, PeakHoursPricingStrategy, and StrategyFactory
  Decorator	AuditLogReservationDecorator and QuotaValidationDecorator
  Observer	SpotEventPublisher and AuditSpotObserver
  Constructor DI	CoreReservationService and FakeParkingSpotRepository
  The existing communication framework and client modules remain unchanged.
  Build & Verify (No MySQL Needed for Domain Tests)
1. Open the root pom.xml in IntelliJ IDEA using BellSoft Liberica Full JDK 25.
2. Sync all Maven projects.
3. Run ParkingDomainPatternsTest. The expected result is 6/6 passing tests.
4. Run OcsfPlusFrameworkTest, ParkingClientServiceTest, and ParkingBoardControllerTest to verify that the existing layers still work.
   Alternatively, run the domain test suite from the project root:
   mvn test -pl parking-server -am -Dtest=ParkingDomainPatternsTest -Dsurefire.failIfNoSpecifiedTests=false
   Verification Checklist
- [ ] test01 - State transitions and lifecycle rules
- [ ] test02 - Strategy selection and peak pricing
- [ ] test03 - Audit log success and conflict recording
- [ ] test04 - Quota validation before audit and repository
- [ ] test05 - Maintenance spot and quota release recovery
- [ ] test06 - Observer event publication and notification
- [ ] OcsfPlusFrameworkTest
- [ ] ParkingClientServiceTest
- [ ] ParkingBoardControllerTest