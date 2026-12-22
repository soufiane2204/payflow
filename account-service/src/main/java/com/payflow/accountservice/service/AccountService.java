package com.payflow.accountservice.service;

import com.payflow.accountservice.client.UserGateway;
import com.payflow.accountservice.dto.*;
import com.payflow.accountservice.entity.*;
import com.payflow.accountservice.exception.*;
import com.payflow.accountservice.repository.AccountRepository;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository repository;
    private final UserGateway userGateway;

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

    @Transactional
    public AccountResponse deposit(Long id, BigDecimal amount) {
        Account account = findActive(id);
        account.setBalance(account.getBalance().add(amount));
        return AccountResponse.from(account);
    }

    @Transactional
    public AccountResponse withdraw(Long id, BigDecimal amount) {
        Account account = findActive(id);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(account.getAccountNumber());
        }
        account.setBalance(account.getBalance().subtract(amount));
        return AccountResponse.from(account);
    }

    private void checkUserExists(Long userId) {
        try {
            userGateway.checkUser(userId);
        } catch (FeignException.NotFound e) {
            throw new UserNotFoundException(userId);
        } catch (CallNotPermittedException | FeignException e) {
            throw new UserServiceUnavailableException();
        }
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = String.format("PF%010d", ThreadLocalRandom.current().nextLong(10_000_000_000L));
        } while (repository.existsByAccountNumber(number));
        return number;
    }

    private Account findActive(Long id) {
        Account account = repository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException(account.getAccountNumber());
        }
        return account;
    }
}