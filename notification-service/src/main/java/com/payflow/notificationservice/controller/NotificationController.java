package com.payflow.notificationservice.controller;

import com.payflow.notificationservice.entity.Notification;
import com.payflow.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/account/{accountId}")
    public List<Notification> getByAccount(@PathVariable Long accountId) {
        return notificationService.findByAccount(accountId);
    }
}