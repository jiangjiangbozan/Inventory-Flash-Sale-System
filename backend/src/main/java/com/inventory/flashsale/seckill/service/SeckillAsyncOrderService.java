package com.inventory.flashsale.seckill.service;

import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.order.entity.OrderItemRecord;
import com.inventory.flashsale.order.entity.OrderRecord;
import com.inventory.flashsale.order.event.OrderCreatedEvent;
import com.inventory.flashsale.order.event.OrderEventPublisher;
import com.inventory.flashsale.order.repository.OrderItemRepository;
import com.inventory.flashsale.order.repository.OrderRepository;
import com.inventory.flashsale.product.entity.Product;
import com.inventory.flashsale.product.repository.ProductRepository;
import com.inventory.flashsale.rank.service.RankingService;
import com.inventory.flashsale.seckill.entity.SeckillActivity;
import com.inventory.flashsale.seckill.message.SeckillOrderMessage;
import com.inventory.flashsale.seckill.repository.SeckillActivityRepository;
import com.inventory.flashsale.seckill.support.SeckillRedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class SeckillAsyncOrderService {

    private static final int ORDER_STATUS_PENDING = 0;

    private final SeckillActivityRepository seckillActivityRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final StringRedisTemplate stringRedisTemplate;
    private final RankingService rankingService;

    public SeckillAsyncOrderService(
        SeckillActivityRepository seckillActivityRepository,
        ProductRepository productRepository,
        OrderRepository orderRepository,
        OrderItemRepository orderItemRepository,
        OrderEventPublisher orderEventPublisher,
        StringRedisTemplate stringRedisTemplate,
        RankingService rankingService
    ) {
        this.seckillActivityRepository = seckillActivityRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderEventPublisher = orderEventPublisher;
        this.stringRedisTemplate = stringRedisTemplate;
        this.rankingService = rankingService;
    }

    @Transactional
    public void createOrder(SeckillOrderMessage message) {
        String doneKey = SeckillRedisKeys.doneKey(message.activityId(), message.userId());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(doneKey))) {
            return;
        }

        String lockKey = SeckillRedisKeys.lockKey(message.activityId(), message.userId());
        Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "1", Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(locked)) {
            return;
        }

        try {
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(doneKey))) {
                return;
            }

            SeckillActivity activity = seckillActivityRepository.findById(message.activityId())
                .orElseThrow(() -> new BusinessException("SECKILL_ACTIVITY_NOT_FOUND", "秒杀活动不存在"));
            Product product = productRepository.findById(activity.getProductId())
                .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "商品不存在"));

            int affectedRows = seckillActivityRepository.decreaseStockIfAvailable(activity.getId());
            if (affectedRows != 1) {
                throw new BusinessException("SECKILL_DB_STOCK_EMPTY", "数据库秒杀库存不足");
            }

            OrderRecord orderRecord = new OrderRecord();
            orderRecord.setUserId(message.userId());
            orderRecord.setTotalPrice(activity.getSeckillPrice());
            orderRecord.setOrderType(1);
            orderRecord.setSeckillActivityId(activity.getId());
            orderRecord.setStatus(ORDER_STATUS_PENDING);
            orderRecord.setCreatedTime(LocalDateTime.now());
            OrderRecord savedOrder = orderRepository.save(orderRecord);

            OrderItemRecord orderItemRecord = new OrderItemRecord();
            orderItemRecord.setOrderId(savedOrder.getId());
            orderItemRecord.setProductId(product.getId());
            orderItemRecord.setQuantity(1);
            orderItemRecord.setPrice(activity.getSeckillPrice());
            orderItemRepository.save(orderItemRecord);

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    stringRedisTemplate.opsForValue().set(doneKey, String.valueOf(savedOrder.getId()));
                    rankingService.increasePurchase(product.getId(), 1);
                    orderEventPublisher.publishOrderCreated(
                        new OrderCreatedEvent(
                            savedOrder.getId(),
                            savedOrder.getUserId(),
                            savedOrder.getTotalPrice(),
                            savedOrder.getCreatedTime()
                        )
                    );
                }

                @Override
                public void afterCompletion(int status) {
                    stringRedisTemplate.delete(lockKey);
                }
            });
        } catch (RuntimeException exception) {
            stringRedisTemplate.delete(lockKey);
            throw exception;
        }
    }
}
