package com.payflow.accountservice.dto;

import com.payflow.accountservice.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(Long id, String accountNumber, Long userId, AccountType type,
                              BigDecimal balance, String currency, AccountStatus status,
                              LocalDateTime createdAt) {

    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getUserId(), a.getType(),
                a.getBalance(), a.getCurrency(), a.getStatus(), a.getCreatedAt());
    }
}