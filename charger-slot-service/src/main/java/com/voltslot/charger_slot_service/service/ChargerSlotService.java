package com.voltslot.charger_slot_service.service;

import com.voltslot.charger_slot_service.dto.ChargerLockRequest;
import com.voltslot.charger_slot_service.dto.ChargerLockResponse;
import com.voltslot.charger_slot_service.dto.ChargerPortResponse;
import com.voltslot.charger_slot_service.entity.ChargerPort;
import com.voltslot.charger_slot_service.entity.ChargerReservationLock;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import com.voltslot.charger_slot_service.entity.LockStatus;
import com.voltslot.charger_slot_service.exception.ConflictException;
import com.voltslot.charger_slot_service.exception.ResourceNotFoundException;
import com.voltslot.charger_slot_service.repository.ChargerPortRepository;
import com.voltslot.charger_slot_service.repository.ChargerReservationLockRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChargerSlotService {

    private final ChargerPortRepository portRepository;
    private final ChargerReservationLockRepository lockRepository;
    private final long lockTtlMinutes;

    public ChargerSlotService(
            ChargerPortRepository portRepository,
            ChargerReservationLockRepository lockRepository,
            @Value("${app.charger-lock.ttl-minutes:5}") long lockTtlMinutes) {
        this.portRepository = portRepository;
        this.lockRepository = lockRepository;
        this.lockTtlMinutes = lockTtlMinutes;
    }

    @Transactional(readOnly = true)
    public List<ChargerPortResponse> listChargers(String zoneCode, ChargerStatus status) {
        List<ChargerPort> ports;
        if (zoneCode != null && !zoneCode.isBlank()) {
            ports = portRepository.findByZoneCodeWithStation(zoneCode.trim());
        } else if (status != null) {
            ports = portRepository.findByStatusWithStation(status);
        } else {
            ports = portRepository.findAllWithStation();
        }
        return ports.stream().map(ChargerPortResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ChargerPortResponse getCharger(Long portId) {
        ChargerPort port = portRepository.findById(portId)
                .orElseThrow(() -> new ResourceNotFoundException("Charger port not found: " + portId));
        return ChargerPortResponse.from(port);
    }

    @Transactional
    public ChargerLockResponse lockCharger(ChargerLockRequest request) {
        String driverId = request.driverId().trim();
        if (lockRepository.existsByDriverIdAndStatusIn(driverId, List.of(LockStatus.LOCKED))) {
            throw new ConflictException("Driver " + driverId + " already has an active charger reservation or session");
        }

        ChargerPort port = portRepository.findByIdForUpdate(request.portId())
                .orElseThrow(() -> new ResourceNotFoundException("Charger port not found: " + request.portId()));

        if (!port.getStation().isActive() || port.getStatus() == ChargerStatus.OFFLINE) {
            throw new ConflictException("Charger port is offline: " + port.getPortCode());
        }
        if (port.getStatus() != ChargerStatus.AVAILABLE) {
            throw new ConflictException("Charger port " + port.getPortCode() + " is currently " + port.getStatus());
        }

        port.setStatus(ChargerStatus.RESERVED);
        portRepository.save(port);

        Instant now = Instant.now();
        ChargerReservationLock lock = lockRepository.save(new ChargerReservationLock(
                UUID.randomUUID().toString(),
                port,
                request.driverId().trim(),
                LockStatus.LOCKED,
                now.plus(lockTtlMinutes, ChronoUnit.MINUTES),
                now
        ));
        return ChargerLockResponse.from(lock);
    }

    @Transactional
    public ChargerLockResponse releaseLock(String lockToken) {
        ChargerReservationLock lock = lockRepository.findByLockTokenForUpdate(lockToken)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation lock not found: " + lockToken));

        if (lock.getStatus() == LockStatus.RELEASED || lock.getStatus() == LockStatus.EXPIRED) {
            return ChargerLockResponse.from(lock);
        }
        return ChargerLockResponse.from(releasePortForLock(lock, LockStatus.RELEASED));
    }

    @Scheduled(fixedDelay = 30_000)
    @Transactional
    public int expireStaleLocks() {
        List<ChargerReservationLock> expired = lockRepository.findExpiredForUpdate(LockStatus.LOCKED, Instant.now());
        for (ChargerReservationLock lock : expired) {
            releasePortForLock(lock, LockStatus.EXPIRED);
        }
        return expired.size();
    }

    private ChargerReservationLock releasePortForLock(ChargerReservationLock lock, LockStatus targetStatus) {
        ChargerPort port = portRepository.findByIdForUpdate(lock.getPort().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Charger port not found: " + lock.getPort().getId()));
        if (port.getStatus() != ChargerStatus.OFFLINE) {
            port.setStatus(ChargerStatus.AVAILABLE);
            portRepository.save(port);
        }
        lock.setStatus(targetStatus);
        return lockRepository.save(lock);
    }
}
