package com.payflow.notificationservice.email;

import com.payflow.notificationservice.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailTaskProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(EmailTask task) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, task);
            log.info("Email task queued for {}", task.to());
        } catch (AmqpException e) {
            // RabbitMQ is down: the notification is still saved
            log.error("Email task not queued for {}", task.to(), e);
        }
    }
}