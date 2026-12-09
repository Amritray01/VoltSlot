package com.voltslot.charger_slot_service.repository;

import com.voltslot.charger_slot_service.entity.ChargerPort;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChargerPortRepository extends JpaRepository<ChargerPort, Long> {

    @Query("SELECT p FROM ChargerPort p JOIN FETCH p.station ORDER BY p.id ASC")
    List<ChargerPort> findAllWithStation();

    @Query("SELECT p FROM ChargerPort p JOIN FETCH p.station s WHERE UPPER(s.zoneCode) = UPPER(:zoneCode) ORDER BY p.id ASC")
    List<ChargerPort> findByZoneCodeWithStation(@Param("zoneCode") String zoneCode);

    @Query("SELECT p FROM ChargerPort p JOIN FETCH p.station WHERE p.status = :status ORDER BY p.id ASC")
    List<ChargerPort> findByStatusWithStation(@Param("status") ChargerStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ChargerPort p WHERE p.id = :id")
    Optional<ChargerPort> findByIdForUpdate(@Param("id") Long id);
}
