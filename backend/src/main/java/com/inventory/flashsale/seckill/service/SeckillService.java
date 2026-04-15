package com.inventory.flashsale.seckill.service;

import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.product.entity.Product;
import com.inventory.flashsale.product.repository.ProductRepository;
import com.inventory.flashsale.seckill.dto.CreateSeckillActivityRequest;
import com.inventory.flashsale.seckill.dto.SeckillActivityResponse;
import com.inventory.flashsale.seckill.dto.SeckillSubmitResponse;
import com.inventory.flashsale.seckill.entity.SeckillActivity;
import com.inventory.flashsale.seckill.message.SeckillOrderMessage;
import com.inventory.flashsale.seckill.message.SeckillOrderPublisher;
import com.inventory.flashsale.seckill.repository.SeckillActivityRepository;
import com.inventory.flashsale.seckill.support.SeckillRedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SeckillService {

    private static final DefaultRedisScript<Long> RATE_LIMIT_SCRIPT = new DefaultRedisScript<>("""
        local current = redis.call('INCR', KEYS[1])
        if current == 1 then
          redis.call('EXPIRE', KEYS[1], ARGV[2])
        end
        if current > tonumber(ARGV[1]) then
          return 0
        end
        return 1
        """, Long.class);

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT = new DefaultRedisScript<>("""
        if redis.call('EXISTS', KEYS[2]) == 1 then
          return -2
        end
        local stock = redis.call('GET', KEYS[1])
        if not stock then
          return -3
        end
        if tonumber(stock) <= 0 then
          return -1
        end
        redis.call('DECR', KEYS[1])
        redis.call('SET', KEYS[2], '1')
        return 1
        """, Long.class);

    private static final int RATE_LIMIT_PER_SECOND = 5;
    private static final int RATE_LIMIT_WINDOW_SECONDS = 1;

    private final SeckillActivityRepository seckillActivityRepository;
    private final ProductRepository productRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final SeckillOrderPublisher seckillOrderPublisher;

    public SeckillService(
        SeckillActivityRepository seckillActivityRepository,
        ProductRepository productRepository,
        StringRedisTemplate stringRedisTemplate,
        SeckillOrderPublisher seckillOrderPublisher
    ) {
        this.seckillActivityRepository = seckillActivityRepository;
        this.productRepository = productRepository;
        this.stringRedisTemplate = stringRedisTemplate;
        this.seckillOrderPublisher = seckillOrderPublisher;
    }

    @Transactional
    public SeckillActivityResponse createActivity(CreateSeckillActivityRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessException("INVALID_ACTIVITY_TIME", "活动结束时间必须晚于开始时间");
        }

        Product product = productRepository.findById(request.productId())
            .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "商品不存在"));

        SeckillActivity activity = new SeckillActivity();
        activity.setProductId(request.productId());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        activity.setSeckillPrice(request.seckillPrice());
        activity.setStock(request.stock());
        activity.setStatus(request.status());

        SeckillActivity savedActivity = seckillActivityRepository.save(activity);
        stringRedisTemplate.opsForValue().set(SeckillRedisKeys.stockKey(savedActivity.getId()), String.valueOf(savedActivity.getStock()));
        return toResponse(savedActivity, product.getName());
    }

    @Transactional(readOnly = true)
    public List<SeckillActivityResponse> listActivities() {
        List<SeckillActivity> activities = seckillActivityRepository.findAllByOrderByStartTimeDesc();
        if (activities.isEmpty()) {
            return List.of();
        }

        Map<Long, String> productNameMap = productRepository.findAllById(
                activities.stream().map(SeckillActivity::getProductId).distinct().toList()
            )
            .stream()
            .collect(Collectors.toMap(Product::getId, Product::getName));

        return activities.stream()
            .map(activity -> toResponse(activity, productNameMap.get(activity.getProductId())))
            .toList();
    }

    public SeckillSubmitResponse submit(Long userId, Long activityId) {
        enforceRateLimit(userId);
        SeckillActivity activity = validateActivity(activityId);

        Long scriptResult = stringRedisTemplate.execute(
            SECKILL_SCRIPT,
            List.of(SeckillRedisKeys.stockKey(activityId), SeckillRedisKeys.userKey(activityId, userId))
        );

        if (scriptResult == null) {
            throw new BusinessException("SECKILL_SUBMIT_ERROR", "秒杀请求处理失败");
        }
        if (scriptResult == -1L) {
            throw new BusinessException("SECKILL_SOLD_OUT", "秒杀库存不足");
        }
        if (scriptResult == -2L) {
            throw new BusinessException("SECKILL_DUPLICATE", "当前活动每人只能抢购一次");
        }
        if (scriptResult == -3L) {
            stringRedisTemplate.opsForValue().setIfAbsent(SeckillRedisKeys.stockKey(activityId), String.valueOf(activity.getStock()));
            throw new BusinessException("SECKILL_STOCK_NOT_PREHEATED", "秒杀库存尚未预热，请重试");
        }

        SeckillOrderMessage message = new SeckillOrderMessage(activityId, userId, LocalDateTime.now());
        try {
            seckillOrderPublisher.publish(message);
        } catch (Exception exception) {
            rollbackRedisReservation(activityId, userId);
            throw new BusinessException("SECKILL_QUEUE_ERROR", "秒杀请求入队失败");
        }
        return new SeckillSubmitResponse(activityId, userId, "秒杀请求已受理，订单正在异步创建");
    }

    private void enforceRateLimit(Long userId) {
        Long allowed = stringRedisTemplate.execute(
            RATE_LIMIT_SCRIPT,
            List.of("rate:limit:user:" + userId),
            String.valueOf(RATE_LIMIT_PER_SECOND),
            String.valueOf(RATE_LIMIT_WINDOW_SECONDS)
        );
        if (allowed == null || allowed == 0L) {
            throw new BusinessException("RATE_LIMITED", "请求过于频繁，请稍后再试");
        }
    }

    private SeckillActivity validateActivity(Long activityId) {
        SeckillActivity activity = seckillActivityRepository.findById(activityId)
            .orElseThrow(() -> new BusinessException("SECKILL_ACTIVITY_NOT_FOUND", "秒杀活动不存在"));

        LocalDateTime now = LocalDateTime.now();
        if (activity.getStatus() == 0 || now.isBefore(activity.getStartTime())) {
            throw new BusinessException("SECKILL_NOT_STARTED", "秒杀活动尚未开始");
        }
        if (activity.getStatus() == 2 || now.isAfter(activity.getEndTime())) {
            throw new BusinessException("SECKILL_ENDED", "秒杀活动已结束");
        }
        return activity;
    }

    private void rollbackRedisReservation(Long activityId, Long userId) {
        stringRedisTemplate.opsForValue().increment(SeckillRedisKeys.stockKey(activityId));
        stringRedisTemplate.delete(SeckillRedisKeys.userKey(activityId, userId));
    }

    private SeckillActivityResponse toResponse(SeckillActivity activity, String productName) {
        return new SeckillActivityResponse(
            activity.getId(),
            activity.getProductId(),
            productName,
            activity.getSeckillPrice(),
            activity.getStock(),
            activity.getStatus(),
            activity.getStartTime(),
            activity.getEndTime()
        );
    }
}
