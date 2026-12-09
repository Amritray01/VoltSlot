package com.voltslot.charger_slot_service.repository;

import com.voltslot.charger_slot_service.entity.ChargingStation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargingStationRepository extends JpaRepository<ChargingStation, Long> {
}
