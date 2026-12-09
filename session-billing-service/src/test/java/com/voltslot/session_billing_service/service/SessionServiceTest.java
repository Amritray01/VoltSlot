package com.voltslot.session_billing_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.voltslot.session_billing_service.client.ChargerSlotClient;
import com.voltslot.session_billing_service.client.GridPricingClient;
import com.voltslot.session_billing_service.dto.ChargerLockResponse;
import com.voltslot.session_billing_service.dto.ChargerPortDto;
import com.voltslot.session_billing_service.dto.ChargingSessionResponse;
import com.voltslot.session_billing_service.dto.GridQuoteResponse;
import com.voltslot.session_billing_service.dto.StartSessionRequest;
import com.voltslot.session_billing_service.entity.SessionStatus;
import com.voltslot.session_billing_service.exception.BusinessValidationException;
import com.voltslot.session_billing_service.exception.SlotConflictException;
import com.voltslot.session_billing_service.repository.ChargingSessionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class SessionServiceTest {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private ChargingSessionRepository sessionRepository;

    @MockitoBean
    private ChargerSlotClient chargerSlotClient;

    @MockitoBean
    private GridPricingClient gridPricingClient;

    @BeforeEach
    void setUp() {
        sessionRepository.deleteAll();
    }

    @Test
    void startCompleteAndOverbookingGuard() {
        when(chargerSlotClient.getCharger(1L)).thenReturn(
                new ChargerPortDto(1L, "NRTH-CCS-01", "CCS2", 150, "AVAILABLE", "STN-NORTH-01", "North Hub", "ZONE-NORTH", "Austin")
        );
        when(gridPricingClient.evaluateQuote(any())).thenReturn(
                new GridQuoteResponse("q-1", "ZONE-NORTH", new BigDecimal("50.00"), new BigDecimal("1.00"), new BigDecimal("0.30"), true, null, Instant.now())
        );
        when(chargerSlotClient.lockCharger(any())).thenReturn(
                new ChargerLockResponse("tok-1", 1L, "NRTH-CCS-01", "ZONE-NORTH", "driver-1", "LOCKED", Instant.now().plusSeconds(300))
        );

        ChargingSessionResponse active = sessionService.startSession(new StartSessionRequest("driver-1", 1L));
        assertThat(active.status()).isEqualTo(SessionStatus.ACTIVE);

        // Same driver cannot start a second session while ACTIVE
        assertThatThrownBy(() -> sessionService.startSession(new StartSessionRequest("driver-1", 2L)))
                .isInstanceOf(SlotConflictException.class);

        ChargingSessionResponse completed = sessionService.completeSession(active.sessionCode(), new BigDecimal("40.00"));
        assertThat(completed.status()).isEqualTo(SessionStatus.COMPLETED);
        assertThat(completed.totalAmountUsd()).isEqualByComparingTo("12.00");
        verify(chargerSlotClient).releaseLock("tok-1");

        // Cannot cancel an already COMPLETED session
        assertThatThrownBy(() -> sessionService.cancelSession(active.sessionCode()))
                .isInstanceOf(SlotConflictException.class);
    }

    @Test
    void cancelReleasesLockAndOverloadRejectsWith422() {
        when(chargerSlotClient.getCharger(2L)).thenReturn(
                new ChargerPortDto(2L, "NRTH-CCS-02", "CCS2", 150, "AVAILABLE", "STN-NORTH-01", "North Hub", "ZONE-NORTH", "Austin")
        );
        when(gridPricingClient.evaluateQuote(any())).thenReturn(
                new GridQuoteResponse("q-2", "ZONE-NORTH", new BigDecimal("55.00"), new BigDecimal("1.00"), new BigDecimal("0.30"), true, null, Instant.now())
        );
        when(chargerSlotClient.lockCharger(any())).thenReturn(
                new ChargerLockResponse("tok-2", 2L, "NRTH-CCS-02", "ZONE-NORTH", "driver-2", "LOCKED", Instant.now().plusSeconds(300))
        );

        ChargingSessionResponse active = sessionService.startSession(new StartSessionRequest("driver-2", 2L));
        ChargingSessionResponse cancelled = sessionService.cancelSession(active.sessionCode());
        assertThat(cancelled.status()).isEqualTo(SessionStatus.CANCELLED);
        verify(chargerSlotClient).releaseLock("tok-2");

        // Grid overload rejection
        when(chargerSlotClient.getCharger(5L)).thenReturn(
                new ChargerPortDto(5L, "AIR-CCS-01", "CCS2", 350, "AVAILABLE", "STN-AIR-01", "Airport Hub", "ZONE-AIRPORT", "Austin")
        );
        when(gridPricingClient.evaluateQuote(any())).thenReturn(
                new GridQuoteResponse("q-3", "ZONE-AIRPORT", new BigDecimal("95.00"), new BigDecimal("1.00"), new BigDecimal("0.40"), false, "Grid overload", Instant.now())
        );
        assertThatThrownBy(() -> sessionService.startSession(new StartSessionRequest("driver-3", 5L)))
                .isInstanceOf(BusinessValidationException.class);
    }
}
