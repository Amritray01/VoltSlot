package com.voltslot.session_billing_service.service;

import com.voltslot.session_billing_service.client.ChargerSlotClient;
import com.voltslot.session_billing_service.client.GridPricingClient;
import com.voltslot.session_billing_service.dto.ChargerLockRequest;
import com.voltslot.session_billing_service.dto.ChargerLockResponse;
import com.voltslot.session_billing_service.dto.ChargerPortDto;
import com.voltslot.session_billing_service.dto.ChargingSessionResponse;
import com.voltslot.session_billing_service.dto.GridQuoteRequest;
import com.voltslot.session_billing_service.dto.GridQuoteResponse;
import com.voltslot.session_billing_service.dto.StartSessionRequest;
import com.voltslot.session_billing_service.entity.ChargingSession;
import com.voltslot.session_billing_service.entity.SessionStatus;
import com.voltslot.session_billing_service.exception.BusinessValidationException;
import com.voltslot.session_billing_service.exception.ResourceNotFoundException;
import com.voltslot.session_billing_service.exception.SlotConflictException;
import com.voltslot.session_billing_service.repository.ChargingSessionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Standard Spring Boot service for EV charging session booking, completion, and cancellation.
 */
@Service
public class SessionService {

    private final ChargingSessionRepository sessionRepository;
    private final ChargerSlotClient chargerSlotClient;
    private final GridPricingClient gridPricingClient;

    public SessionService(
            ChargingSessionRepository sessionRepository,
            ChargerSlotClient chargerSlotClient,
            GridPricingClient gridPricingClient) {
        this.sessionRepository = sessionRepository;
        this.chargerSlotClient = chargerSlotClient;
        this.gridPricingClient = gridPricingClient;
    }

    public ChargingSessionResponse startSession(StartSessionRequest request) {
        String driverId = request.driverId().trim();
        if (sessionRepository.existsByDriverIdAndStatus(driverId, SessionStatus.ACTIVE)) {
            throw new SlotConflictException("Driver " + driverId + " already has an active charging session");
        }

        ChargerPortDto port = chargerSlotClient.getCharger(request.portId());
        if (!"AVAILABLE".equalsIgnoreCase(port.status())) {
            throw new SlotConflictException("Charger port " + port.portCode() + " is " + port.status());
        }

        GridQuoteResponse quote = gridPricingClient.evaluateQuote(new GridQuoteRequest(
                driverId,
                port.zoneCode(),
                port.powerKw()
        ));
        if (!quote.approved()) {
            throw new BusinessValidationException(quote.rejectionReason());
        }

        ChargerLockResponse lock = chargerSlotClient.lockCharger(new ChargerLockRequest(port.id(), driverId));
        String sessionCode = "VS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Instant now = Instant.now();

        try {
            ChargingSession session = sessionRepository.save(new ChargingSession(
                    sessionCode,
                    driverId,
                    port.stationCode(),
                    port.id(),
                    port.portCode(),
                    port.zoneCode(),
                    lock.lockToken(),
                    quote.quoteRef(),
                    quote.effectiveRatePerKwh(),
                    SessionStatus.ACTIVE,
                    now,
                    now
            ));
            return ChargingSessionResponse.from(session);
        } catch (RuntimeException ex) {
            try {
                chargerSlotClient.releaseLock(lock.lockToken());
            } catch (RuntimeException ignored) {
                // 5-minute TTL expiry in charger-slot-service reclaims the port
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<ChargingSessionResponse> listSessions(String driverId) {
        List<ChargingSession> sessions = (driverId != null && !driverId.isBlank())
                ? sessionRepository.findByDriverIdOrderByCreatedAtDesc(driverId.trim())
                : sessionRepository.findTop50ByOrderByCreatedAtDesc();
        return sessions.stream().map(ChargingSessionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ChargingSessionResponse getSession(String sessionCode) {
        return ChargingSessionResponse.from(findSession(sessionCode));
    }

    public ChargingSessionResponse completeSession(String sessionCode, BigDecimal kwhDelivered) {
        ChargingSession session = findSession(sessionCode);
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new SlotConflictException("Only ACTIVE sessions can be completed; current=" + session.getStatus());
        }
        BigDecimal total = kwhDelivered.multiply(session.getRatePerKwh()).setScale(2, RoundingMode.HALF_UP);
        session.setKwhDelivered(kwhDelivered);
        session.setTotalAmountUsd(total);
        session.setStatus(SessionStatus.COMPLETED);
        ChargingSession saved = sessionRepository.save(session);

        chargerSlotClient.releaseLock(session.getLockToken());
        return ChargingSessionResponse.from(saved);
    }

    public ChargingSessionResponse cancelSession(String sessionCode) {
        ChargingSession session = findSession(sessionCode);
        if (session.getStatus() == SessionStatus.CANCELLED) {
            return ChargingSessionResponse.from(session);
        }
        if (session.getStatus() == SessionStatus.COMPLETED) {
            throw new SlotConflictException("Cannot cancel COMPLETED session: " + sessionCode);
        }
        session.setStatus(SessionStatus.CANCELLED);
        ChargingSession saved = sessionRepository.save(session);
        chargerSlotClient.releaseLock(session.getLockToken());
        return ChargingSessionResponse.from(saved);
    }

    private ChargingSession findSession(String sessionCode) {
        return sessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionCode));
    }
}
