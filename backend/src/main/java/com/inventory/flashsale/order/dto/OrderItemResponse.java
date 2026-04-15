package com.inventory.flashsale.order.dto;

public record OrderItemResponse(
    Long orderItemId,
    Long productId,
    Integer quantity,
    Long price
) {
}

