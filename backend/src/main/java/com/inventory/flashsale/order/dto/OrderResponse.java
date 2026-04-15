package com.inventory.flashsale.order.dto;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long orderId,
    Long userId,
    Long totalPrice,
    Integer orderType,
    Long seckillActivityId,
    Integer status,
    LocalDateTime createdTime,
    List<OrderItemResponse> items
) {
}
