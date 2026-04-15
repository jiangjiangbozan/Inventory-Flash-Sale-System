package com.inventory.flashsale.order.event;

import java.time.LocalDateTime;

public record OrderCreatedEvent(
    Long orderId,
    Long userId,
    Long totalPrice,
    LocalDateTime createdTime
) {
}

