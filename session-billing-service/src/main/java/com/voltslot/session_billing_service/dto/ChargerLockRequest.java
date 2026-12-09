package com.voltslot.session_billing_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ChargerLockRequest(Long portId, String driverId) {}
