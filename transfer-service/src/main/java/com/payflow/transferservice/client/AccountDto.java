package com.payflow.transferservice.client;

import java.math.BigDecimal;

public record AccountDto(Long id, String accountNumber, BigDecimal balance) {}