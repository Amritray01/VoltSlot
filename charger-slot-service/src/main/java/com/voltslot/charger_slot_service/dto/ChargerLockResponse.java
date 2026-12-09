package com.voltslot.charger_slot_service.dto;

import com.voltslot.charger_slot_service.entity.ChargerReservationLock;
import com.voltslot.charger_slot_service.entity.LockStatus;
import java.time.Instant;

public record ChargerLockResponse(
        String lockToken,
        Long portId,
        String portCode,
        String zoneCode,
        String driverId,
        LockStatus status,
        Instant expiresAt
) {
    public static ChargerLockResponse from(ChargerReservationLock lock) {
        return new ChargerLockResponse(
                lock.getLockToken(),
                lock.getPort().getId(),
                lock.getPort().getPortCode(),
                lock.getPort().getStation().getZoneCode(),
                lock.getDriverId(),
                lock.getStatus(),
                lock.getExpiresAt()
        );
    }
}
