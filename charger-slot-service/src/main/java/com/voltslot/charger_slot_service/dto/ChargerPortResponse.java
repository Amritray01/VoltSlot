package com.voltslot.charger_slot_service.dto;

import com.voltslot.charger_slot_service.entity.ChargerPort;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import com.voltslot.charger_slot_service.entity.ConnectorType;

public record ChargerPortResponse(
        Long id,
        String portCode,
        ConnectorType connectorType,
        Integer powerKw,
        ChargerStatus status,
        String stationCode,
        String stationName,
        String zoneCode,
        String city
) {
    public static ChargerPortResponse from(ChargerPort port) {
        return new ChargerPortResponse(
                port.getId(),
                port.getPortCode(),
                port.getConnectorType(),
                port.getPowerKw(),
                port.getStatus(),
                port.getStation().getStationCode(),
                port.getStation().getName(),
                port.getStation().getZoneCode(),
                port.getStation().getCity()
        );
    }
}
