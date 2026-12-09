package com.voltslot.grid_pricing_service.service;

import com.voltslot.grid_pricing_service.dto.GridQuoteRequest;
import com.voltslot.grid_pricing_service.dto.GridQuoteResponse;
import com.voltslot.grid_pricing_service.dto.SubstationResponse;
import com.voltslot.grid_pricing_service.entity.GridQuoteEvaluation;
import com.voltslot.grid_pricing_service.entity.GridSubstation;
import com.voltslot.grid_pricing_service.exception.ResourceNotFoundException;
import com.voltslot.grid_pricing_service.repository.GridQuoteEvaluationRepository;
import com.voltslot.grid_pricing_service.repository.GridSubstationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GridPricingService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final BigDecimal SURGE_THRESHOLD = new BigDecimal("75.00");
    private static final BigDecimal SURGE_MULTIPLIER = new BigDecimal("1.50");
    private static final BigDecimal NORMAL_MULTIPLIER = new BigDecimal("1.00");

    private final GridSubstationRepository substationRepository;
    private final GridQuoteEvaluationRepository evaluationRepository;

    public GridPricingService(
            GridSubstationRepository substationRepository,
            GridQuoteEvaluationRepository evaluationRepository) {
        this.substationRepository = substationRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional(readOnly = true)
    public List<SubstationResponse> listSubstations() {
        return substationRepository.findAll().stream()
                .map(SubstationResponse::from)
                .toList();
    }

    @Transactional
    public SubstationResponse updateLoad(String zoneCode, Integer currentLoadKw) {
        GridSubstation substation = substationRepository.findByZoneCodeIgnoreCase(zoneCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Substation zone not found: " + zoneCode));
        int boundedLoad = Math.min(currentLoadKw, substation.getMaxCapacityKw());
        substation.setCurrentLoadKw(boundedLoad);
        return SubstationResponse.from(substationRepository.save(substation));
    }

    @Transactional
    public GridQuoteResponse evaluateQuote(GridQuoteRequest request) {
        String zone = request.zoneCode().trim().toUpperCase();
        GridSubstation substation = substationRepository.findByZoneCodeIgnoreCase(zone)
                .orElseThrow(() -> new ResourceNotFoundException("Substation zone not found: " + zone));

        int projectedKw = substation.getCurrentLoadKw() + request.requestedPowerKw();
        BigDecimal loadPctAfter = BigDecimal.valueOf(projectedKw)
                .multiply(ONE_HUNDRED)
                .divide(BigDecimal.valueOf(substation.getMaxCapacityKw()), 2, RoundingMode.HALF_UP);

        boolean overloaded = loadPctAfter.compareTo(substation.getOverloadThresholdPct()) >= 0;
        boolean surge = !overloaded && loadPctAfter.compareTo(SURGE_THRESHOLD) >= 0;

        BigDecimal multiplier = surge ? SURGE_MULTIPLIER : NORMAL_MULTIPLIER;
        BigDecimal effectiveRate = substation.getBaseRatePerKwh()
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);

        String reason = overloaded
                ? "Grid overload in " + zone + ": projected " + loadPctAfter + "% >= limit "
                        + substation.getOverloadThresholdPct() + "%"
                : null;

        GridQuoteEvaluation saved = evaluationRepository.save(new GridQuoteEvaluation(
                UUID.randomUUID().toString(),
                request.driverId().trim(),
                zone,
                request.requestedPowerKw(),
                loadPctAfter,
                multiplier,
                effectiveRate,
                !overloaded,
                reason,
                Instant.now()
        ));
        return GridQuoteResponse.from(saved);
    }
}
