package com.voltslot.grid_pricing_service.dto;

import com.voltslot.grid_pricing_service.entity.GridQuoteEvaluation;
import java.math.BigDecimal;
import java.time.Instant;

public record GridQuoteResponse(
        String quoteRef,
        String zoneCode,
        BigDecimal loadPctAfter,
        BigDecimal appliedMultiplier,
        BigDecimal effectiveRatePerKwh,
        boolean approved,
        String rejectionReason,
        Instant evaluatedAt
) {
    public static GridQuoteResponse from(GridQuoteEvaluation e) {
        return new GridQuoteResponse(
                e.getQuoteRef(),
                e.getZoneCode(),
                e.getLoadPctAfter(),
                e.getAppliedMultiplier(),
                e.getEffectiveRatePerKwh(),
                e.isApproved(),
                e.getRejectionReason(),
                e.getEvaluatedAt()
        );
    }
}
