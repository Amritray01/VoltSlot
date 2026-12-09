package com.voltslot.session_billing_service.dto;

import java.math.BigDecimal;

public record ChargerPortDto(
        Long id,
        String portCode,
        String connectorType,
        Integer powerKw,
        String status,
        String stationCode,
        String stationName,
        String zoneCode,
        String city
) {}
