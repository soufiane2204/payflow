package com.payflow.transferservice.dto;

import com.payflow.transferservice.entity.Transfer;
import com.payflow.transferservice.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        Long id,
        String reference,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        TransferStatus status,
        String failureReason,
        LocalDateTime createdAt
) {
    public static TransferResponse from(Transfer t) {
        return new TransferResponse(
                t.getId(),
                t.getReference(),
                t.getFromAccountId(),
                t.getToAccountId(),
                t.getAmount(),
                t.getStatus(),
                t.getFailureReason(),
                t.getCreatedAt()
        );
    }
}