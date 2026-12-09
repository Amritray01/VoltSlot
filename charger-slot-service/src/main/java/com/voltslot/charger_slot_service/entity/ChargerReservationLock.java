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
import java.time.Instant;

@Entity
@Table(
    name = "charger_reservation_locks",
    indexes = {
        @Index(name = "idx_lock_status_expires", columnList = "status, expires_at")
    }
)
public class ChargerReservationLock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String lockToken;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "port_id", nullable = false)
    private ChargerPort port;

    @Column(nullable = false, length = 80)
    private String driverId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LockStatus status;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Instant createdAt;

    protected ChargerReservationLock() {}

    public ChargerReservationLock(String lockToken, ChargerPort port, String driverId, LockStatus status, Instant expiresAt, Instant createdAt) {
        this.lockToken = lockToken;
        this.port = port;
        this.driverId = driverId;
        this.status = status;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getLockToken() { return lockToken; }
    public ChargerPort getPort() { return port; }
    public String getDriverId() { return driverId; }
    public LockStatus getStatus() { return status; }
    public void setStatus(LockStatus status) { this.status = status; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getCreatedAt() { return createdAt; }
}
