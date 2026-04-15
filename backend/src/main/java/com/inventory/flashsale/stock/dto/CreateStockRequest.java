package com.inventory.flashsale.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateStockRequest(
    @NotNull(message = "商品ID不能为空")
    Long productId,
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    Integer quantity
) {
}

