package com.payflow.notificationservice.event;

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
) {}