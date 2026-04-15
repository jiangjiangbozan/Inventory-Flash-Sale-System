package com.inventory.flashsale.notification.messaging;

import com.inventory.flashsale.config.AppRabbitProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.inventory.flashsale.notification.service.NotificationService;
import com.inventory.flashsale.order.event.OrderCreatedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.features", name = "rabbitmq-enabled", havingValue = "true", matchIfMissing = true)
public class OrderNotificationConsumer {

    private final NotificationService notificationService;

    public OrderNotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "#{@appRabbitProperties.queue.orderNotify}")
    public void onOrderCreated(OrderCreatedEvent event) {
        notificationService.notifyOrderCreated(event);
    }
}
