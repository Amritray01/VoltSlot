package com.voltslot.grid_pricing_service.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.voltslot.grid_pricing_service.dto.GridQuoteRequest;
import com.voltslot.grid_pricing_service.dto.GridQuoteResponse;
import com.voltslot.grid_pricing_service.entity.GridSubstation;
import com.voltslot.grid_pricing_service.repository.GridQuoteEvaluationRepository;
import com.voltslot.grid_pricing_service.repository.GridSubstationRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GridPricingServiceTest {

    @Autowired
    private GridPricingService gridPricingService;

    @Autowired
    private GridSubstationRepository substationRepository;

    @Autowired
    private GridQuoteEvaluationRepository evaluationRepository;

    @BeforeEach
    void setUp() {
        evaluationRepository.deleteAll();
        substationRepository.deleteAll();
        substationRepository.save(new GridSubstation(
                "ZONE-TEST", "Test Sub", 1000, 350, new BigDecimal("0.30"), new BigDecimal("90.00")
        ));
    }

    @Test
    void appliesNormalSurgeAndOverloadRules() {
        GridQuoteResponse normal = gridPricingService.evaluateQuote(new GridQuoteRequest("d1", "ZONE-TEST", 150));
        assertThat(normal.approved()).isTrue();
        assertThat(normal.appliedMultiplier()).isEqualByComparingTo("1.00");
        assertThat(normal.effectiveRatePerKwh()).isEqualByComparingTo("0.30");

        gridPricingService.updateLoad("ZONE-TEST", 680);
        GridQuoteResponse surge = gridPricingService.evaluateQuote(new GridQuoteRequest("d1", "ZONE-TEST", 150));
        assertThat(surge.approved()).isTrue();
        assertThat(surge.appliedMultiplier()).isEqualByComparingTo("1.50");
        assertThat(surge.effectiveRatePerKwh()).isEqualByComparingTo("0.45");

        gridPricingService.updateLoad("ZONE-TEST", 850);
        GridQuoteResponse overload = gridPricingService.evaluateQuote(new GridQuoteRequest("d1", "ZONE-TEST", 150));
        assertThat(overload.approved()).isFalse();
        assertThat(overload.rejectionReason()).contains("Grid overload");
    }
}
