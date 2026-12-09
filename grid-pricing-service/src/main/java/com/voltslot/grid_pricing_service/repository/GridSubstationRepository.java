package com.voltslot.grid_pricing_service.repository;

import com.voltslot.grid_pricing_service.entity.GridSubstation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GridSubstationRepository extends JpaRepository<GridSubstation, Long> {
    Optional<GridSubstation> findByZoneCodeIgnoreCase(String zoneCode);
}
