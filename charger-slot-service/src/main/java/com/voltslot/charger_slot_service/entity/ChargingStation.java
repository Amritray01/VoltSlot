package com.voltslot.charger_slot_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "charging_stations")
public class ChargingStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String stationCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 32)
    private String zoneCode;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false)
    private boolean active = true;

    protected ChargingStation() {}

    public ChargingStation(String stationCode, String name, String zoneCode, String city, boolean active) {
        this.stationCode = stationCode;
        this.name = name;
        this.zoneCode = zoneCode;
        this.city = city;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getStationCode() { return stationCode; }
    public String getName() { return name; }
    public String getZoneCode() { return zoneCode; }
    public String getCity() { return city; }
    public boolean isActive() { return active; }
}
