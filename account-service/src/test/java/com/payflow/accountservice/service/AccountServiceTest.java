package com.payflow.accountservice.service;

import com.payflow.accountservice.client.UserClient;
import com.payflow.accountservice.dto.AccountRequest;
import com.payflow.accountservice.dto.AccountResponse;
import com.payflow.accountservice.entity.Account;
import com.payflow.accountservice.entity.AccountStatus;
import com.payflow.accountservice.entity.AccountType;
import com.payflow.accountservice.exception.AccountNotActiveException;
import com.payflow.accountservice.exception.AccountNotFoundException;
import com.payflow.accountservice.exception.InsufficientBalanceException;
import com.payflow.accountservice.exception.UserNotFoundException;
import com.payflow.accountservice.repository.AccountRepository;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;   // fake DB

    @Mock
    private UserClient userClient;          // fake user-service

    @InjectMocks
    private AccountService service;         // the real class we test

    private Account account;

    @BeforeEach
    void setUp() {
        account = Account.builder()
                .id(1L)
                .accountNumber("PF0000000001")
                .userId(1L)
                .type(AccountType.CURRENT)
                .balance(new BigDecimal("200"))
                .currency("MAD")
                .status(AccountStatus.ACTIVE)
                .build();
    }

    // ---------- create ----------

    @Test
    void create_userExists_savesAccount() {
        Account newAccount = Account.builder()
                .id(2L).accountNumber("PF0000000002").userId(1L)
                .type(AccountType.SAVINGS).balance(BigDecimal.ZERO)
                .currency("MAD").status(AccountStatus.ACTIVE)
                .build();
        when(repository.save(any(Account.class))).thenReturn(newAccount);

        AccountResponse response = service.create(new AccountRequest(1L, AccountType.SAVINGS));

        assertThat(response.id()).isEqualTo(2L);
        assertThat(response.balance()).isEqualByComparingTo("0");
        verify(userClient).getUserById(1L);              // it asked user-service
        verify(repository).save(any(Account.class));
    }

    @Test
    void create_userDoesNotExist_throws_andNeverSaves() {
        FeignException.NotFound notFound = mock(FeignException.NotFound.class);
        when(userClient.getUserById(99L)).thenThrow(notFound);   // user-service answers 404

        assertThatThrownBy(() -> service.create(new AccountRequest(99L, AccountType.CURRENT)))
                .isInstanceOf(UserNotFoundException.class);

        verify(repository, never()).save(any());
    }

    // ---------- getById / getByUserId ----------

    @Test
    void getById_exists_returnsAccount() {
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponse response = service.getById(1L);

        assertThat(response.accountNumber()).isEqualTo("PF0000000001");
    }

    @Test
    void getById_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void getByUserId_returnsUserAccounts() {
        when(repository.findByUserId(1L)).thenReturn(List.of(account));

        List<AccountResponse> result = service.getByUserId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).userId()).isEqualTo(1L);
    }

    // ---------- deposit ----------

    @Test
    void deposit_addsToBalance() {
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponse response = service.deposit(1L, new BigDecimal("100"));

        assertThat(response.balance()).isEqualByComparingTo("300");   // 200 + 100
    }

    @Test
    void deposit_accountNotActive_throws() {
        account.setStatus(AccountStatus.BLOCKED);
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> service.deposit(1L, new BigDecimal("100")))
                .isInstanceOf(AccountNotActiveException.class);
    }

    // ---------- withdraw ----------

    @Test
    void withdraw_enoughMoney_subtractsFromBalance() {
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponse response = service.withdraw(1L, new BigDecimal("50"));

        assertThat(response.balance()).isEqualByComparingTo("150");   // 200 - 50
    }

    @Test
    void withdraw_notEnoughMoney_throws_andBalanceUnchanged() {
        when(repository.findById(1L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> service.withdraw(1L, new BigDecimal("500")))
                .isInstanceOf(InsufficientBalanceException.class);

        assertThat(account.getBalance()).isEqualByComparingTo("200");  // nothing taken
    }

    @Test
    void withdraw_accountNotFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.withdraw(99L, new BigDecimal("50")))
                .isInstanceOf(AccountNotFoundException.class);
    }
}