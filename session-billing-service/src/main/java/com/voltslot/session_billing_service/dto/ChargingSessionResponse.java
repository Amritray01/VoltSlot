package com.voltslot.session_billing_service.dto;

import com.voltslot.session_billing_service.entity.ChargingSession;
import com.voltslot.session_billing_service.entity.SessionStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record ChargingSessionResponse(
        String sessionCode,
        String driverId,
        String stationCode,
        Long portId,
        String portCode,
        String zoneCode,
        String lockToken,
        String quoteRef,
        BigDecimal ratePerKwh,
        BigDecimal kwhDelivered,
        BigDecimal totalAmountUsd,
        SessionStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static ChargingSessionResponse from(ChargingSession s) {
        return new ChargingSessionResponse(
                s.getSessionCode(),
                s.getDriverId(),
                s.getStationCode(),
                s.getPortId(),
                s.getPortCode(),
                s.getZoneCode(),
                s.getLockToken(),
                s.getQuoteRef(),
                s.getRatePerKwh(),
                s.getKwhDelivered(),
                s.getTotalAmountUsd(),
                s.getStatus(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
