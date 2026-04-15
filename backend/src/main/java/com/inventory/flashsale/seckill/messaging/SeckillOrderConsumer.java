package com.inventory.flashsale.seckill.messaging;

import com.inventory.flashsale.seckill.message.SeckillOrderMessage;
import com.inventory.flashsale.seckill.service.SeckillAsyncOrderService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.features", name = "rabbitmq-enabled", havingValue = "true", matchIfMissing = true)
public class SeckillOrderConsumer {

    private final SeckillAsyncOrderService seckillAsyncOrderService;

    public SeckillOrderConsumer(SeckillAsyncOrderService seckillAsyncOrderService) {
        this.seckillAsyncOrderService = seckillAsyncOrderService;
    }

    @RabbitListener(queues = "#{@appRabbitProperties.queue.orderCreate}")
    public void onSeckillOrderMessage(SeckillOrderMessage message) {
        seckillAsyncOrderService.createOrder(message);
    }
}
