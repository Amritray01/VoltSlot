package com.voltslot.charger_slot_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChargerLockRequest(
        @NotNull Long portId,
        @NotBlank @Size(max = 80) String driverId
) {
}
