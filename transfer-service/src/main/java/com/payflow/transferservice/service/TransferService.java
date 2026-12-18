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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository repository;
    private final AccountClient accountClient;

    public TransferResponse transfer(String idempotencyKey, TransferRequest req) {
        // 1. Idempotency: same key = same transfer, never executed twice
        Optional<Transfer> existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return TransferResponse.from(existing.get());
        }

        if (req.fromAccountId().equals(req.toAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // 2. Save as PENDING first: there's a trace even if something crashes
        Transfer transfer = repository.save(Transfer.builder()
                .reference("TR" + System.currentTimeMillis())
                .idempotencyKey(idempotencyKey)
                .fromAccountId(req.fromAccountId())
                .toAccountId(req.toAccountId())
                .amount(req.amount())
                .status(TransferStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build());

        AmountDto amount = new AmountDto(req.amount());

        // 3. Withdraw from the source account
        try {
            accountClient.withdraw(req.fromAccountId(), amount);
        } catch (FeignException e) {
            return fail(transfer, "Withdraw failed (HTTP " + e.status() + ")");
        }

        // 4. Deposit to the target account, and if it fails, COMPENSATE
        try {
            accountClient.deposit(req.toAccountId(), amount);
        } catch (FeignException e) {
            accountClient.deposit(req.fromAccountId(), amount); // give the money back
            return fail(transfer, "Deposit failed (HTTP " + e.status() + "), money returned");
        }

        transfer.setStatus(TransferStatus.COMPLETED);
        return TransferResponse.from(repository.save(transfer));
    }

    public TransferResponse getById(Long id) {
        return repository.findById(id)
                .map(TransferResponse::from)
                .orElseThrow(() -> new TransferNotFoundException(id));
    }

    private TransferResponse fail(Transfer transfer, String reason) {
        transfer.setStatus(TransferStatus.FAILED);
        transfer.setFailureReason(reason);
        return TransferResponse.from(repository.save(transfer));
    }
}