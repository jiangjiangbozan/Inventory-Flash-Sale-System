package com.inventory.flashsale.product.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 128, message = "商品名称长度不能超过128")
    String name,
    @NotNull(message = "商品价格不能为空")
    @Min(value = 1, message = "商品价格必须大于0")
    Long price,
    String description,
    @NotNull(message = "商品状态不能为空")
    @Min(value = 0, message = "商品状态非法")
    @Max(value = 1, message = "商品状态非法")
    Integer status
) {
}

