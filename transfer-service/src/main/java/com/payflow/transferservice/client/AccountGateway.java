package com.payflow.transferservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;

@Component
@RequiredArgsConstructor
public class AccountGateway {
    private final AccountClient accountClient;


    @CircuitBreaker(name = "accountService")
    public AccountDto withdraw(Long accountId , AmountDto amount){
        return accountClient.withdraw(accountId, amount);
    }

    @CircuitBreaker(name = "accountService")
    public AccountDto deposit(Long accountId , AmountDto amount){
        return accountClient.deposit(accountId, amount);
    }
    public AccountDto refund(Long accountId, AmountDto amount) {
        return accountClient.deposit(accountId, amount);
    }
}
