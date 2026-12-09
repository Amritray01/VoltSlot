package com.voltslot.grid_pricing_service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateLoadRequest(
        @NotNull @Min(0) @Max(10000) Integer currentLoadKw
) {
}
