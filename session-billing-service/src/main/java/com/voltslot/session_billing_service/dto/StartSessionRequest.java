package com.voltslot.session_billing_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StartSessionRequest(
        @NotBlank @Size(max = 80) String driverId,
        @NotNull Long portId
) {
}
