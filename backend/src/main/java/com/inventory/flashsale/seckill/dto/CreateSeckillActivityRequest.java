package com.inventory.flashsale.seckill.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateSeckillActivityRequest(
    @NotNull(message = "商品ID不能为空")
    Long productId,
    @NotNull(message = "活动开始时间不能为空")
    LocalDateTime startTime,
    @NotNull(message = "活动结束时间不能为空")
    LocalDateTime endTime,
    @NotNull(message = "秒杀价不能为空")
    @Min(value = 1, message = "秒杀价必须大于0")
    Long seckillPrice,
    @NotNull(message = "秒杀库存不能为空")
    @Min(value = 1, message = "秒杀库存必须大于0")
    Integer stock,
    @NotNull(message = "活动状态不能为空")
    @Min(value = 0, message = "活动状态非法")
    @Max(value = 2, message = "活动状态非法")
    Integer status
) {
}

