package com.inventory.flashsale.order.event;

import com.inventory.flashsale.config.AppRabbitProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Primary
@Component
@ConditionalOnProperty(prefix = "app.features", name = "rabbitmq-enabled", havingValue = "true", matchIfMissing = true)
public class RabbitOrderEventPublisher implements OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final AppRabbitProperties appRabbitProperties;

    public RabbitOrderEventPublisher(RabbitTemplate rabbitTemplate, AppRabbitProperties appRabbitProperties) {
        this.rabbitTemplate = rabbitTemplate;
        this.appRabbitProperties = appRabbitProperties;
    }

    @Override
    public void publishOrderCreated(OrderCreatedEvent event) {
        rabbitTemplate.convertAndSend(
            appRabbitProperties.getExchange().getOrder(),
            appRabbitProperties.getRoutingKey().getOrderNotify(),
            event
        );
    }
}
