package com.voltslot.charger_slot_service.repository;

import com.voltslot.charger_slot_service.entity.ChargerReservationLock;
import com.voltslot.charger_slot_service.entity.LockStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChargerReservationLockRepository extends JpaRepository<ChargerReservationLock, Long> {

    boolean existsByDriverIdAndStatusIn(String driverId, Collection<LockStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM ChargerReservationLock l WHERE l.lockToken = :lockToken")
    Optional<ChargerReservationLock> findByLockTokenForUpdate(@Param("lockToken") String lockToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM ChargerReservationLock l WHERE l.status = :status AND l.expiresAt < :cutoff ORDER BY l.port.id ASC, l.id ASC")
    List<ChargerReservationLock> findExpiredForUpdate(@Param("status") LockStatus status, @Param("cutoff") Instant cutoff);
}
