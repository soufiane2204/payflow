package com.payflow.notificationservice.email;

import com.payflow.notificationservice.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailTaskConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onEmailTask(EmailTask task) {
        log.info("Sending email to {}", task.to());
        emailService.send(task);
        log.info("Email sent to {}", task.to());
    }
}