package com.wiremit.transfer.dto.response;

import com.wiremit.transfer.entity.Transfer;
import com.wiremit.transfer.enums.TransferStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Safe, read-only representation returned to API clients. */
public record TransferResponse(
        UUID id,
        UUID customerId,
        UUID recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String currency,
        TransferStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    /** Copies persisted transfer fields without exposing JPA entity objects. */
    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getTotal(),
                transfer.getCurrency(),
                transfer.getStatus(),
                transfer.getCreatedAt(),
                transfer.getUpdatedAt()
        );
    }
}
