package com.payflow.transferservice.service;

import com.payflow.transferservice.client.AccountClient;
import com.payflow.transferservice.client.AmountDto;
import com.payflow.transferservice.dto.TransferRequest;
import com.payflow.transferservice.dto.TransferResponse;
import com.payflow.transferservice.entity.Transfer;
import com.payflow.transferservice.entity.TransferStatus;
import com.payflow.transferservice.exception.TransferNotFoundException;
import com.payflow.transferservice.repository.TransferRepository;
import feign.FeignException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository repository;

    @Mock
    private AccountClient accountClient;

    @InjectMocks
    private TransferService service;

    private TransferRequest request;
    private AmountDto amount;
    private Transfer transfer;

    @BeforeEach
    void setUp() {
        request = new TransferRequest(1L, 2L, new BigDecimal("100"));
        amount = new AmountDto(new BigDecimal("100"));

        transfer = Transfer.builder()
                .id(1L)
                .reference("TR123")
                .idempotencyKey("key-1")
                .fromAccountId(1L)
                .toAccountId(2L)
                .amount(new BigDecimal("100"))
                .status(TransferStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void transfer_success_completed() {
        when(repository.save(any(Transfer.class))).thenReturn(transfer);

        TransferResponse response = service.transfer("key-1", request);

        assertThat(response.status()).isEqualTo(TransferStatus.COMPLETED);
        verify(accountClient).withdraw(1L, amount);
        verify(accountClient).deposit(2L, amount);
    }

    @Test
    void transfer_sameKeyAgain_returnsOldTransfer_andMovesNoMoney() {
        transfer.setStatus(TransferStatus.COMPLETED);
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(transfer));

        TransferResponse response = service.transfer("key-1", request);

        assertThat(response.id()).isEqualTo(1L);
        verify(accountClient, never()).withdraw(any(), any());
        verify(accountClient, never()).deposit(any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void transfer_sameAccount_throws() {
        TransferRequest sameAccount = new TransferRequest(1L, 1L, new BigDecimal("100"));

        assertThatThrownBy(() -> service.transfer("key-2", sameAccount))
                .isInstanceOf(IllegalArgumentException.class);

        verify(accountClient, never()).withdraw(any(), any());
    }

    @Test
    void transfer_withdrawFails_failed_andNoDeposit() {
        when(repository.save(any(Transfer.class))).thenReturn(transfer);
        FeignException conflict = mock(FeignException.class);
        when(conflict.status()).thenReturn(409);
        when(accountClient.withdraw(1L, amount)).thenThrow(conflict);

        TransferResponse response = service.transfer("key-3", request);

        assertThat(response.status()).isEqualTo(TransferStatus.FAILED);
        assertThat(response.failureReason()).isEqualTo("Withdraw failed (HTTP 409)");
        verify(accountClient, never()).deposit(any(), any());
    }

    @Test
    void transfer_depositFails_moneyGivenBack() {
        when(repository.save(any(Transfer.class))).thenReturn(transfer);
        FeignException notFound = mock(FeignException.class);
        when(notFound.status()).thenReturn(404);
        when(accountClient.deposit(2L, amount)).thenThrow(notFound);

        TransferResponse response = service.transfer("key-4", request);

        assertThat(response.status()).isEqualTo(TransferStatus.FAILED);
        assertThat(response.failureReason()).isEqualTo("Deposit failed (HTTP 404), money returned");
        verify(accountClient).withdraw(1L, amount);
        verify(accountClient).deposit(1L, amount);
    }

    @Test
    void getById_exists_returnsTransfer() {
        when(repository.findById(1L)).thenReturn(Optional.of(transfer));

        TransferResponse response = service.getById(1L);

        assertThat(response.reference()).isEqualTo("TR123");
    }

    @Test
    void getById_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(TransferNotFoundException.class);
    }
}