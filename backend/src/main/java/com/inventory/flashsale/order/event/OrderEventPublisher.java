package com.inventory.flashsale.order.event;

public interface OrderEventPublisher {

    void publishOrderCreated(OrderCreatedEvent event);
}

