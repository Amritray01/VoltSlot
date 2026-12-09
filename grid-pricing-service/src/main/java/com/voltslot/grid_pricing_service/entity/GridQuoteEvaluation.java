package com.voltslot.grid_pricing_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "grid_quote_evaluations")
public class GridQuoteEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String quoteRef;

    @Column(nullable = false, length = 80)
    private String driverId;

    @Column(nullable = false, length = 32)
    private String zoneCode;

    @Column(nullable = false)
    private Integer requestedPowerKw;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal loadPctAfter;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal appliedMultiplier;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal effectiveRatePerKwh;

    @Column(nullable = false)
    private boolean approved;

    @Column(length = 500)
    private String rejectionReason;

    @Column(nullable = false)
    private Instant evaluatedAt;

    protected GridQuoteEvaluation() {}

    public GridQuoteEvaluation(
            String quoteRef,
            String driverId,
            String zoneCode,
            Integer requestedPowerKw,
            BigDecimal loadPctAfter,
            BigDecimal appliedMultiplier,
            BigDecimal effectiveRatePerKwh,
            boolean approved,
            String rejectionReason,
            Instant evaluatedAt) {
        this.quoteRef = quoteRef;
        this.driverId = driverId;
        this.zoneCode = zoneCode;
        this.requestedPowerKw = requestedPowerKw;
        this.loadPctAfter = loadPctAfter;
        this.appliedMultiplier = appliedMultiplier;
        this.effectiveRatePerKwh = effectiveRatePerKwh;
        this.approved = approved;
        this.rejectionReason = rejectionReason;
        this.evaluatedAt = evaluatedAt;
    }

    public String getQuoteRef() { return quoteRef; }
    public String getDriverId() { return driverId; }
    public String getZoneCode() { return zoneCode; }
    public Integer getRequestedPowerKw() { return requestedPowerKw; }
    public BigDecimal getLoadPctAfter() { return loadPctAfter; }
    public BigDecimal getAppliedMultiplier() { return appliedMultiplier; }
    public BigDecimal getEffectiveRatePerKwh() { return effectiveRatePerKwh; }
    public boolean isApproved() { return approved; }
    public String getRejectionReason() { return rejectionReason; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
}
