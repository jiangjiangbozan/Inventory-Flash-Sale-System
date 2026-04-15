package com.inventory.flashsale.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockAdjustRequest(
    @NotNull(message = "库存变更数量不能为空")
    @Min(value = 1, message = "库存变更数量必须大于0")
    Integer quantity
) {
}

