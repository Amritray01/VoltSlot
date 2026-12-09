package com.voltslot.grid_pricing_service.dto;

import com.voltslot.grid_pricing_service.entity.GridSubstation;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record SubstationResponse(
        Long id,
        String zoneCode,
        String substationName,
        Integer maxCapacityKw,
        Integer currentLoadKw,
        BigDecimal loadPct,
        BigDecimal baseRatePerKwh,
        BigDecimal overloadThresholdPct,
        String tier
) {
    public static SubstationResponse from(GridSubstation s) {
        BigDecimal pct = BigDecimal.valueOf(s.getCurrentLoadKw())
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(s.getMaxCapacityKw()), 2, RoundingMode.HALF_UP);
        String tier = pct.compareTo(s.getOverloadThresholdPct()) >= 0
                ? "OVERLOAD"
                : pct.compareTo(new BigDecimal("75.00")) >= 0 ? "SURGE" : "NORMAL";
        return new SubstationResponse(
                s.getId(),
                s.getZoneCode(),
                s.getSubstationName(),
                s.getMaxCapacityKw(),
                s.getCurrentLoadKw(),
                pct,
                s.getBaseRatePerKwh(),
                s.getOverloadThresholdPct(),
                tier
        );
    }
}
