package com.voltslot.session_billing_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "charging_sessions",
    indexes = {
        @Index(name = "idx_session_driver", columnList = "driverId")
    }
)
public class ChargingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String sessionCode;

    @Column(nullable = false, length = 80)
    private String driverId;

    @Column(nullable = false, length = 40)
    private String stationCode;

    @Column(nullable = false)
    private Long portId;

    @Column(nullable = false, length = 40)
    private String portCode;

    @Column(nullable = false, length = 32)
    private String zoneCode;

    @Column(nullable = false, length = 64)
    private String lockToken;

    @Column(nullable = false, length = 64)
    private String quoteRef;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal ratePerKwh;

    @Column(precision = 8, scale = 2)
    private BigDecimal kwhDelivered;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmountUsd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ChargingSession() {}

    public ChargingSession(
            String sessionCode,
            String driverId,
            String stationCode,
            Long portId,
            String portCode,
            String zoneCode,
            String lockToken,
            String quoteRef,
            BigDecimal ratePerKwh,
            SessionStatus status,
            Instant createdAt,
            Instant updatedAt) {
        this.sessionCode = sessionCode;
        this.driverId = driverId;
        this.stationCode = stationCode;
        this.portId = portId;
        this.portCode = portCode;
        this.zoneCode = zoneCode;
        this.lockToken = lockToken;
        this.quoteRef = quoteRef;
        this.ratePerKwh = ratePerKwh;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public String getSessionCode() { return sessionCode; }
    public String getDriverId() { return driverId; }
    public String getStationCode() { return stationCode; }
    public Long getPortId() { return portId; }
    public String getPortCode() { return portCode; }
    public String getZoneCode() { return zoneCode; }
    public String getLockToken() { return lockToken; }
    public String getQuoteRef() { return quoteRef; }
    public BigDecimal getRatePerKwh() { return ratePerKwh; }
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public BigDecimal getKwhDelivered() { return kwhDelivered; }
    public void setKwhDelivered(BigDecimal kwhDelivered) { this.kwhDelivered = kwhDelivered; }
    public BigDecimal getTotalAmountUsd() { return totalAmountUsd; }
    public void setTotalAmountUsd(BigDecimal totalAmountUsd) { this.totalAmountUsd = totalAmountUsd; }
    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
