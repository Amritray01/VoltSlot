package com.voltslot.session_billing_service.controller;

import com.voltslot.session_billing_service.dto.ChargingSessionResponse;
import com.voltslot.session_billing_service.dto.CompleteSessionRequest;
import com.voltslot.session_billing_service.dto.StartSessionRequest;
import com.voltslot.session_billing_service.service.SessionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChargingSessionResponse startSession(@Valid @RequestBody StartSessionRequest request) {
        return sessionService.startSession(request);
    }

    @GetMapping
    public List<ChargingSessionResponse> listSessions(@RequestParam(required = false) String driverId) {
        return sessionService.listSessions(driverId);
    }

    @GetMapping("/{sessionCode}")
    public ChargingSessionResponse getSession(@PathVariable String sessionCode) {
        return sessionService.getSession(sessionCode);
    }

    @PostMapping("/{sessionCode}/complete")
    public ChargingSessionResponse completeSession(
            @PathVariable String sessionCode,
            @Valid @RequestBody CompleteSessionRequest request) {
        return sessionService.completeSession(sessionCode, request.kwhDelivered());
    }

    @PostMapping("/{sessionCode}/cancel")
    public ChargingSessionResponse cancelSession(@PathVariable String sessionCode) {
        return sessionService.cancelSession(sessionCode);
    }
}
