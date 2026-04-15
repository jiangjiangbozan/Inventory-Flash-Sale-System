package com.inventory.flashsale.seckill.message;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.features", name = "rabbitmq-enabled", havingValue = "false")
public class NoOpSeckillOrderPublisher implements SeckillOrderPublisher {

    @Override
    public void publish(SeckillOrderMessage message) {
        // RabbitMQ publisher is added in stage 7.
    }
}
