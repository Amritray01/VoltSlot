package com.voltslot.session_billing_service.repository;

import com.voltslot.session_billing_service.entity.ChargingSession;
import com.voltslot.session_billing_service.entity.SessionStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargingSessionRepository extends JpaRepository<ChargingSession, Long> {
    Optional<ChargingSession> findBySessionCode(String sessionCode);
    boolean existsByDriverIdAndStatus(String driverId, SessionStatus status);
    List<ChargingSession> findByDriverIdOrderByCreatedAtDesc(String driverId);
    List<ChargingSession> findTop50ByOrderByCreatedAtDesc();
}
