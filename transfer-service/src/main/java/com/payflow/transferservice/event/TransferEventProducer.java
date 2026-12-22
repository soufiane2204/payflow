package com.payflow.transferservice.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferEventProducer {

    private final KafkaTemplate<String, TransferEvent> kafkaTemplate;

    public void publish(TransferEvent event) {
        try {
            // topic, key, message
            kafkaTemplate.send("transfer-events", event.transferId().toString(), event)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Event not sent for transfer {}", event.transferId(), error);
                        } else {
                            log.info("Event sent for transfer {}", event.transferId());
                        }
                    });
        } catch (Exception e) {
            // the money already moved: a Kafka problem must not break the transfer
            log.error("Kafka unavailable for transfer {}", event.transferId(), e);
        }
    }
}