package com.payflow.notificationservice.service;

import com.payflow.notificationservice.email.EmailTask;
import com.payflow.notificationservice.email.EmailTaskProducer;
import com.payflow.notificationservice.entity.Notification;
import com.payflow.notificationservice.event.TransferEvent;
import com.payflow.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final EmailTaskProducer emailTaskProducer;

    @Transactional
    public void handle(TransferEvent event) {
        // idempotence: Kafka can deliver the same message twice
        if (repository.existsByTransferId(event.transferId())) {
            log.info("Transfer {} already processed, ignored", event.transferId());
            return;
        }

        if ("COMPLETED".equals(event.status())) {
            notify(event, event.fromAccountId(), "You sent " + event.amount() + " MAD");
            notify(event, event.toAccountId(), "You received " + event.amount() + " MAD");
        } else {
            notify(event, event.fromAccountId(), "Your transfer of " + event.amount() + " MAD failed");
        }
        log.info("Notifications saved for transfer {}", event.transferId());
    }

    @Transactional(readOnly = true)
    public List<Notification> findByAccount(Long accountId) {
        return repository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    private void notify(TransferEvent event, Long accountId, String message) {
        repository.save(Notification.builder()
                .transferId(event.transferId())
                .accountId(accountId)
                .message(message)
                .createdAt(LocalDateTime.now())
                .build());

        // fake address for now
        emailTaskProducer.send(new EmailTask(
                "account" + accountId + "@payflow.test",
                "PayFlow: transfer " + event.reference(),
                message));
    }
}