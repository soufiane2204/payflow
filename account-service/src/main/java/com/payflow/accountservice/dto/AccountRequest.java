package com.payflow.accountservice.dto;

import com.payflow.accountservice.entity.AccountType;
import jakarta.validation.constraints.NotNull;

public record AccountRequest(
        @NotNull Long userId,
        @NotNull AccountType type
) {}