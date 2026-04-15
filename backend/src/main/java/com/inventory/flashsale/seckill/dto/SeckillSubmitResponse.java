package com.inventory.flashsale.seckill.dto;

public record SeckillSubmitResponse(
    Long activityId,
    Long userId,
    String message
) {
}

