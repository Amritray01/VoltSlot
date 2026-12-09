package com.voltslot.grid_pricing_service.config;

import com.voltslot.grid_pricing_service.entity.GridSubstation;
import com.voltslot.grid_pricing_service.repository.GridSubstationRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GridDataSeeder implements CommandLineRunner {

    private final GridSubstationRepository substationRepository;

    public GridDataSeeder(GridSubstationRepository substationRepository) {
        this.substationRepository = substationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (substationRepository.count() > 0) {
            return;
        }
        substationRepository.saveAll(List.of(
                new GridSubstation("ZONE-NORTH", "North Tech Substation", 1000, 350, new BigDecimal("0.30"), new BigDecimal("90.00")),
                new GridSubstation("ZONE-DOWNTOWN", "Downtown Grid Tie", 1000, 680, new BigDecimal("0.35"), new BigDecimal("90.00")),
                new GridSubstation("ZONE-AIRPORT", "Airport High-Load Feed", 1000, 880, new BigDecimal("0.40"), new BigDecimal("90.00"))
        ));
    }
}
