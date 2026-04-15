package com.inventory.flashsale.notification.repository;

import com.inventory.flashsale.notification.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
}

