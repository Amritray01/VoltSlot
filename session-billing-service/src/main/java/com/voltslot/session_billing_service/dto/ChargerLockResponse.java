package com.voltslot.session_billing_service.dto;

import java.time.Instant;

public record ChargerLockResponse(
        String lockToken,
        Long portId,
        String portCode,
        String zoneCode,
        String driverId,
        String status,
        Instant expiresAt
) {}
