package com.inventory.flashsale.seckill.dto;

import java.time.LocalDateTime;

public record SeckillActivityResponse(
    Long activityId,
    Long productId,
    String productName,
    Long seckillPrice,
    Integer stock,
    Integer status,
    LocalDateTime startTime,
    LocalDateTime endTime
) {
}

