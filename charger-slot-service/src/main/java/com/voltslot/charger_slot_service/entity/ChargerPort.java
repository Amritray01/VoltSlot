package com.voltslot.charger_slot_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(
    name = "charger_ports",
    indexes = {
        @Index(name = "idx_charger_station", columnList = "station_id"),
        @Index(name = "idx_charger_status", columnList = "status")
    }
)
public class ChargerPort {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private ChargingStation station;

    @Column(nullable = false, unique = true, length = 40)
    private String portCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConnectorType connectorType;

    @Column(nullable = false)
    private Integer powerKw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChargerStatus status;

    @Version
    private Long version;

    protected ChargerPort() {}

    public ChargerPort(ChargingStation station, String portCode, ConnectorType connectorType, Integer powerKw, ChargerStatus status) {
        this.station = station;
        this.portCode = portCode;
        this.connectorType = connectorType;
        this.powerKw = powerKw;
        this.status = status;
    }

    public Long getId() { return id; }
    public ChargingStation getStation() { return station; }
    public String getPortCode() { return portCode; }
    public ConnectorType getConnectorType() { return connectorType; }
    public Integer getPowerKw() { return powerKw; }
    public ChargerStatus getStatus() { return status; }
    public void setStatus(ChargerStatus status) { this.status = status; }
}
