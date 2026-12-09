package com.voltslot.grid_pricing_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GridQuoteRequest(
        @NotBlank @Size(max = 80) String driverId,
        @NotBlank @Size(max = 32) String zoneCode,
        @NotNull @Min(1) @Max(1000) Integer requestedPowerKw
) {
}
