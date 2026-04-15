package com.inventory.flashsale.seckill.support;

public final class SeckillRedisKeys {

    private SeckillRedisKeys() {
    }

    public static String stockKey(Long activityId) {
        return "seckill:stock:" + activityId;
    }

    public static String userKey(Long activityId, Long userId) {
        return "seckill:user:" + activityId + ":" + userId;
    }

    public static String doneKey(Long activityId, Long userId) {
        return "seckill:order:done:" + activityId + ":" + userId;
    }

    public static String lockKey(Long activityId, Long userId) {
        return "lock:seckill:order:" + activityId + ":" + userId;
    }
}

