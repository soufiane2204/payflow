package com.payflow.accountservice.service;

import com.payflow.accountservice.client.UserClient;
import com.payflow.accountservice.dto.*;
import com.payflow.accountservice.entity.*;
import com.payflow.accountservice.exception.*;
import com.payflow.accountservice.repository.AccountRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository repository;
    private final UserClient userClient;

    public AccountResponse create(AccountRequest req) {
        checkUserExists(req.userId());

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .userId(req.userId())
                .type(req.type())
                .balance(BigDecimal.ZERO)
                .currency("MAD")
                .status(AccountStatus.ACTIVE)
                .build();
        return AccountResponse.from(repository.save(account));
    }

    public AccountResponse getById(Long id) {
        return repository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    public List<AccountResponse> getByUserId(Long userId) {
        return repository.findByUserId(userId).stream().map(AccountResponse::from).toList();
    }

    private void checkUserExists(Long userId) {
        try {
            userClient.getUserById(userId);   // HTTP call to user-service
        } catch (FeignException.NotFound e) {
            throw new UserNotFoundException(userId);
        }
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = String.format("PF%010d", ThreadLocalRandom.current().nextLong(10_000_000_000L));
        } while (repository.existsByAccountNumber(number));
        return number;
    }
}