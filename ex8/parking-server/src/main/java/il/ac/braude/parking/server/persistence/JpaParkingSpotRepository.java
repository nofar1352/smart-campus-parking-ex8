package il.ac.braude.parking.server.persistence;

import il.ac.braude.parking.common.ParkingSpotDTO;
import il.ac.braude.parking.server.ParkingSpotRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import jakarta.persistence.TypedQuery;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Hibernate / JPA implementation of ParkingSpotRepository (solved baseline from Exercise 7).
 */
public class JpaParkingSpotRepository implements ParkingSpotRepository {

    @Override
    public List<ParkingSpotDTO> findByZone(String zoneName) throws SQLException {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            TypedQuery<ParkingSpotEntity> query = em.createQuery(
                    "SELECT p FROM ParkingSpotEntity p WHERE p.zoneName = :zone ORDER BY p.spotId",
                    ParkingSpotEntity.class);
            query.setParameter("zone", zoneName);
            return query.getResultList().stream().map(ParkingSpotEntity::toDto).toList();
        } catch (RuntimeException ex) {
            throw new SQLException("JPA findByZone failed for zone " + zoneName, ex);
        }
    }

    @Override
    public Optional<ParkingSpotDTO> findById(String spotId) throws SQLException {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
            return Optional.ofNullable(entity).map(ParkingSpotEntity::toDto);
        } catch (RuntimeException ex) {
            throw new SQLException("JPA findById failed for spot " + spotId, ex);
        }
    }

    @Override
    public Optional<ParkingSpotDTO> reserveSpot(String spotId, String studentId, int expectedVersion) throws SQLException {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
                if (entity == null || !entity.isAvailable() || entity.getVersion() != expectedVersion) {
                    tx.rollback();
                    return Optional.empty();
                }
                entity.setStatus("RESERVED");
                entity.setReservedBy(studentId);
                tx.commit();
                return Optional.of(entity.toDto());
            } catch (OptimisticLockException | RollbackException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                return Optional.empty();
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new SQLException("JPA reserveSpot failed for spot " + spotId, ex);
            }
        }
    }

    @Override
    public Optional<ParkingSpotDTO> releaseSpot(String spotId, String studentId) throws SQLException {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                ParkingSpotEntity entity = em.find(ParkingSpotEntity.class, spotId);
                if (entity == null || !"RESERVED".equals(entity.getStatus()) || !studentId.equals(entity.getReservedBy())) {
                    tx.rollback();
                    return Optional.empty();
                }
                entity.setStatus("AVAILABLE");
                entity.setReservedBy(null);
                tx.commit();
                return Optional.of(entity.toDto());
            } catch (OptimisticLockException | RollbackException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                return Optional.empty();
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new SQLException("JPA releaseSpot failed for spot " + spotId, ex);
            }
        }
    }

    @Override
    public void resetAllSpotsForTesting() throws SQLException {
        try (EntityManager em = JpaUtil.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createQuery("UPDATE ParkingSpotEntity p SET p.status = 'AVAILABLE', p.reservedBy = NULL, p.version = 1")
                        .executeUpdate();
                tx.commit();
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new SQLException("JPA resetAllSpotsForTesting failed", ex);
            }
        }
    }
}
