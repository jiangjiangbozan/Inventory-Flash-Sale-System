package com.inventory.flashsale.seckill.service;

import com.inventory.flashsale.seckill.entity.SeckillActivity;
import com.inventory.flashsale.seckill.repository.SeckillActivityRepository;
import com.inventory.flashsale.seckill.support.SeckillRedisKeys;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SeckillCacheWarmUpService {

    private final SeckillActivityRepository seckillActivityRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public SeckillCacheWarmUpService(
        SeckillActivityRepository seckillActivityRepository,
        StringRedisTemplate stringRedisTemplate
    ) {
        this.seckillActivityRepository = seckillActivityRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUpSeckillStock() {
        List<SeckillActivity> activities = seckillActivityRepository.findByStatusInAndEndTimeAfter(
            List.of(0, 1),
            LocalDateTime.now()
        );
        for (SeckillActivity activity : activities) {
            stringRedisTemplate.opsForValue().setIfAbsent(SeckillRedisKeys.stockKey(activity.getId()), String.valueOf(activity.getStock()));
        }
    }
}
