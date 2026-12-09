package com.voltslot.charger_slot_service.config;

import com.voltslot.charger_slot_service.entity.ChargerPort;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import com.voltslot.charger_slot_service.entity.ChargingStation;
import com.voltslot.charger_slot_service.entity.ConnectorType;
import com.voltslot.charger_slot_service.repository.ChargerPortRepository;
import com.voltslot.charger_slot_service.repository.ChargingStationRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ChargerDataSeeder implements CommandLineRunner {

    private final ChargingStationRepository stationRepository;
    private final ChargerPortRepository portRepository;

    public ChargerDataSeeder(ChargingStationRepository stationRepository, ChargerPortRepository portRepository) {
        this.stationRepository = stationRepository;
        this.portRepository = portRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (stationRepository.count() > 0) {
            return;
        }
        ChargingStation north = stationRepository.save(new ChargingStation("STN-NORTH-01", "North Tech Park Hub", "ZONE-NORTH", "Austin", true));
        ChargingStation downtown = stationRepository.save(new ChargingStation("STN-DT-01", "Downtown Central Plaza", "ZONE-DOWNTOWN", "Austin", true));
        ChargingStation airport = stationRepository.save(new ChargingStation("STN-AIR-01", "Airport Express Superhub", "ZONE-AIRPORT", "Austin", true));

        portRepository.saveAll(List.of(
                new ChargerPort(north, "NRTH-CCS-01", ConnectorType.CCS2, 150, ChargerStatus.AVAILABLE),
                new ChargerPort(north, "NRTH-NACS-02", ConnectorType.NACS, 250, ChargerStatus.AVAILABLE),
                new ChargerPort(downtown, "DTWN-CCS-01", ConnectorType.CCS2, 150, ChargerStatus.AVAILABLE),
                new ChargerPort(downtown, "DTWN-NACS-02", ConnectorType.NACS, 250, ChargerStatus.AVAILABLE),
                new ChargerPort(airport, "AIR-CCS-01", ConnectorType.CCS2, 350, ChargerStatus.AVAILABLE),
                new ChargerPort(airport, "AIR-CHAD-02", ConnectorType.CHADEMO, 50, ChargerStatus.AVAILABLE)
        ));
    }
}
