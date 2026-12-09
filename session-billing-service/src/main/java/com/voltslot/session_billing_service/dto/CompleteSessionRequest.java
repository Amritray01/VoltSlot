package com.voltslot.session_billing_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CompleteSessionRequest(
        @NotNull @DecimalMin("0.10") @Digits(integer = 6, fraction = 2) BigDecimal kwhDelivered
) {
}
