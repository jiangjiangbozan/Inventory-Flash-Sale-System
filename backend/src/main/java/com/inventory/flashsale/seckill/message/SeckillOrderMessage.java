package com.inventory.flashsale.seckill.message;

import java.time.LocalDateTime;

public record SeckillOrderMessage(
    Long activityId,
    Long userId,
    LocalDateTime requestTime
) {
}

