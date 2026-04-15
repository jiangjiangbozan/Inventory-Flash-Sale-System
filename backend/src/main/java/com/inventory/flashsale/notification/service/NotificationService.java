package com.inventory.flashsale.notification.service;

import com.inventory.flashsale.notification.entity.NotificationLog;
import com.inventory.flashsale.notification.repository.NotificationLogRepository;
import com.inventory.flashsale.order.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final int NOTIFY_SUCCESS = 0;

    private final NotificationLogRepository notificationLogRepository;

    public NotificationService(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    @Transactional
    public void notifyOrderCreated(OrderCreatedEvent event) {
        String smsMessage = "订单 " + event.orderId() + " 创建成功，短信通知已发送";
        String emailMessage = "订单 " + event.orderId() + " 创建成功，邮件通知已发送";

        log.info("Simulated SMS notification: userId={}, orderId={}", event.userId(), event.orderId());
        log.info("Simulated Email notification: userId={}, orderId={}", event.userId(), event.orderId());

        notificationLogRepository.saveAll(List.of(
            buildLog(event, "SMS", smsMessage),
            buildLog(event, "EMAIL", emailMessage)
        ));
    }

    private NotificationLog buildLog(OrderCreatedEvent event, String channel, String message) {
        NotificationLog notificationLog = new NotificationLog();
        notificationLog.setOrderId(event.orderId());
        notificationLog.setUserId(event.userId());
        notificationLog.setChannel(channel);
        notificationLog.setStatus(NOTIFY_SUCCESS);
        notificationLog.setMessage(message);
        notificationLog.setRetryCount(0);
        notificationLog.setCreatedTime(LocalDateTime.now());
        return notificationLog;
    }
}

