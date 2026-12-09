package com.voltslot.grid_pricing_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "grid_substations")
public class GridSubstation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String zoneCode;

    @Column(nullable = false, length = 120)
    private String substationName;

    @Column(nullable = false)
    private Integer maxCapacityKw;

    @Column(nullable = false)
    private Integer currentLoadKw;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal baseRatePerKwh;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal overloadThresholdPct;

    protected GridSubstation() {}

    public GridSubstation(
            String zoneCode,
            String substationName,
            Integer maxCapacityKw,
            Integer currentLoadKw,
            BigDecimal baseRatePerKwh,
            BigDecimal overloadThresholdPct) {
        this.zoneCode = zoneCode;
        this.substationName = substationName;
        this.maxCapacityKw = maxCapacityKw;
        this.currentLoadKw = currentLoadKw;
        this.baseRatePerKwh = baseRatePerKwh;
        this.overloadThresholdPct = overloadThresholdPct;
    }

    public Long getId() { return id; }
    public String getZoneCode() { return zoneCode; }
    public String getSubstationName() { return substationName; }
    public Integer getMaxCapacityKw() { return maxCapacityKw; }
    public Integer getCurrentLoadKw() { return currentLoadKw; }
    public void setCurrentLoadKw(Integer currentLoadKw) { this.currentLoadKw = currentLoadKw; }
    public BigDecimal getBaseRatePerKwh() { return baseRatePerKwh; }
    public BigDecimal getOverloadThresholdPct() { return overloadThresholdPct; }
}
