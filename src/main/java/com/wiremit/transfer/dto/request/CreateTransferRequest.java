package com.wiremit.transfer.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

/** Input accepted when a customer requests a transfer. */
public record CreateTransferRequest(
        @NotNull(message = "customerId is required.")
        UUID customerId,

        @NotNull(message = "recipientId is required.")
        UUID recipientId,

        @NotNull(message = "amount is required.")
        @DecimalMin(value = "10.00", message = "Amount must be at least USD 10.00.")
        @DecimalMax(value = "1000.00", message = "Amount cannot exceed USD 1,000.00.")
        @Digits(integer = 4, fraction = 2, message = "Amount can have no more than two decimal places.")
        BigDecimal amount
) {
}
