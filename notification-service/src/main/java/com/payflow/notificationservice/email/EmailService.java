package com.payflow.notificationservice.email;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void send(EmailTask task) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("no-reply@payflow.test");
        mail.setTo(task.to());
        mail.setSubject(task.subject());
        mail.setText(task.body());
        mailSender.send(mail);
    }
}