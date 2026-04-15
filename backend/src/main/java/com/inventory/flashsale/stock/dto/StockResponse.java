package com.inventory.flashsale.stock.dto;

public record StockResponse(
    Long stockId,
    Long productId,
    Integer quantity,
    Integer version
) {
}

