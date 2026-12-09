package com.voltslot.charger_slot_service.controller;

import com.voltslot.charger_slot_service.dto.ChargerLockRequest;
import com.voltslot.charger_slot_service.dto.ChargerLockResponse;
import com.voltslot.charger_slot_service.dto.ChargerPortResponse;
import com.voltslot.charger_slot_service.entity.ChargerStatus;
import com.voltslot.charger_slot_service.service.ChargerSlotService;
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
@RequestMapping("/api/chargers")
public class ChargerController {

    private final ChargerSlotService chargerSlotService;

    public ChargerController(ChargerSlotService chargerSlotService) {
        this.chargerSlotService = chargerSlotService;
    }

    @GetMapping
    public List<ChargerPortResponse> listChargers(
            @RequestParam(required = false) String zoneCode,
            @RequestParam(required = false) ChargerStatus status) {
        return chargerSlotService.listChargers(zoneCode, status);
    }

    @GetMapping("/{portId}")
    public ChargerPortResponse getCharger(@PathVariable Long portId) {
        return chargerSlotService.getCharger(portId);
    }

    @PostMapping("/lock")
    @ResponseStatus(HttpStatus.CREATED)
    public ChargerLockResponse lockCharger(@Valid @RequestBody ChargerLockRequest request) {
        return chargerSlotService.lockCharger(request);
    }

    @PostMapping("/locks/{lockToken}/release")
    public ChargerLockResponse releaseLock(@PathVariable String lockToken) {
        return chargerSlotService.releaseLock(lockToken);
    }
}
