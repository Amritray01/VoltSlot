package com.voltslot.session_billing_service.dto;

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
) {}
