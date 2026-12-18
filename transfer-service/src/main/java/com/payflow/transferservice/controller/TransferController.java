package com.payflow.transferservice.controller;

import com.payflow.transferservice.dto.TransferRequest;
import com.payflow.transferservice.dto.TransferResponse;
import com.payflow.transferservice.entity.TransferStatus;
import com.payflow.transferservice.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService service;

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                     @Valid @RequestBody TransferRequest request) {
        TransferResponse response = service.transfer(idempotencyKey, request);

        HttpStatus status = response.status() == TransferStatus.COMPLETED
                ? HttpStatus.CREATED                 // 201: money moved
                : HttpStatus.UNPROCESSABLE_CONTENT;  // 422: recorded, but failed

        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/{id}")
    public TransferResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }
}