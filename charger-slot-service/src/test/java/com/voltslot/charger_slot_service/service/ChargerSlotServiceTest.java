package com.voltslot.charger_slot_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.voltslot.charger_slot_service.dto.ChargerLockRequest;
import com.voltslot.charger_slot_service.dto.ChargerLockResponse;
import com.voltslot.charger_slot_service.entity.ChargerPort;
import com.voltslot.charger_slot_service.entity.ChargerReservationLock;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import com.voltslot.charger_slot_service.entity.ChargingStation;
import com.voltslot.charger_slot_service.entity.ConnectorType;
import com.voltslot.charger_slot_service.entity.LockStatus;
import com.voltslot.charger_slot_service.exception.ConflictException;
import com.voltslot.charger_slot_service.repository.ChargerPortRepository;
import com.voltslot.charger_slot_service.repository.ChargerReservationLockRepository;
import com.voltslot.charger_slot_service.repository.ChargingStationRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ChargerSlotServiceTest {

    @Autowired
    private ChargerSlotService chargerSlotService;

    @Autowired
    private ChargingStationRepository stationRepository;

    @Autowired
    private ChargerPortRepository portRepository;

    @Autowired
    private ChargerReservationLockRepository lockRepository;

    private ChargerPort port;

    @BeforeEach
    void setUp() {
        lockRepository.deleteAll();
        portRepository.deleteAll();
        stationRepository.deleteAll();

        ChargingStation station = stationRepository.save(
                new ChargingStation("STN-T1", "Test Hub", "ZONE-NORTH", "Austin", true)
        );
        port = portRepository.save(
                new ChargerPort(station, "T1-CCS-01", ConnectorType.CCS2, 150, ChargerStatus.AVAILABLE)
        );
    }

    @Test
    void lockPreventsDoubleBookingAndReleaseFreesPort() {
        ChargerLockResponse lock = chargerSlotService.lockCharger(new ChargerLockRequest(port.getId(), "driver-1"));
        assertThat(lock.status()).isEqualTo(LockStatus.LOCKED);
        assertThat(portRepository.findById(port.getId()).orElseThrow().getStatus()).isEqualTo(ChargerStatus.RESERVED);

        assertThatThrownBy(() -> chargerSlotService.lockCharger(new ChargerLockRequest(port.getId(), "driver-2")))
                .isInstanceOf(ConflictException.class);

        ChargerLockResponse released = chargerSlotService.releaseLock(lock.lockToken());
        assertThat(released.status()).isEqualTo(LockStatus.RELEASED);
        assertThat(portRepository.findById(port.getId()).orElseThrow().getStatus()).isEqualTo(ChargerStatus.AVAILABLE);
    }

    @Test
    void expiredLockAutoReclaimsPortOnSchedule() {
        port.setStatus(ChargerStatus.RESERVED);
        portRepository.save(port);
        String token = UUID.randomUUID().toString();
        lockRepository.save(new ChargerReservationLock(
                token, port, "driver-1", LockStatus.LOCKED, Instant.now().minusSeconds(30), Instant.now().minusSeconds(330)
        ));

        int reclaimed = chargerSlotService.expireStaleLocks();
        assertThat(reclaimed).isEqualTo(1);
        assertThat(portRepository.findById(port.getId()).orElseThrow().getStatus()).isEqualTo(ChargerStatus.AVAILABLE);
        assertThat(lockRepository.findAll().getFirst().getStatus()).isEqualTo(LockStatus.EXPIRED);
    }

    @Test
    void sameDriverCannotLockTwoChargersAtOnce() {
        ChargingStation s2 = stationRepository.save(new ChargingStation("STN-T2", "Hub 2", "ZONE-DOWNTOWN", "Austin", true));
        ChargerPort port2 = portRepository.save(new ChargerPort(s2, "T2-CCS-01", ConnectorType.CCS2, 150, ChargerStatus.AVAILABLE));

        ChargerLockResponse lock1 = chargerSlotService.lockCharger(new ChargerLockRequest(port.getId(), "driver-1"));
        assertThatThrownBy(() -> chargerSlotService.lockCharger(new ChargerLockRequest(port2.getId(), "driver-1")))
                .isInstanceOf(ConflictException.class);

        chargerSlotService.releaseLock(lock1.lockToken());
        ChargerLockResponse lock2 = chargerSlotService.lockCharger(new ChargerLockRequest(port2.getId(), "driver-1"));
        assertThat(lock2.status()).isEqualTo(LockStatus.LOCKED);
    }
}
