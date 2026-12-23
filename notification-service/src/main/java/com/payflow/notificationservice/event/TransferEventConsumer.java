package com.payflow.notificationservice.event;

import com.payflow.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "transfer-events")
    public void onTransferEvent(TransferEvent event) {
        notificationService.handle(event);
    }
}