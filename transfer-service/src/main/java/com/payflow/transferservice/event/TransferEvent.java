package com.payflow.transferservice.event;

import com.payflow.transferservice.entity.Transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferEvent(
        Long transferId,
        String reference,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        String status,
        String failureReason,
        LocalDateTime createdAt
) {
    public static TransferEvent from(Transfer t) {
        return new TransferEvent(t.getId(), t.getReference(), t.getFromAccountId(),
                t.getToAccountId(), t.getAmount(), t.getStatus().name(),
                t.getFailureReason(), t.getCreatedAt());
    }
}