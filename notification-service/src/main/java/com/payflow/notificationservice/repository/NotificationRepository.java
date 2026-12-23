package com.payflow.notificationservice.repository;

import com.payflow.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByTransferId(Long transferId);

    List<Notification> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}