package com.inventory.flashsale.order.service;

import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.order.dto.CreateOrderItemRequest;
import com.inventory.flashsale.order.dto.CreateOrderRequest;
import com.inventory.flashsale.order.dto.OrderItemResponse;
import com.inventory.flashsale.order.dto.OrderResponse;
import com.inventory.flashsale.order.entity.OrderItemRecord;
import com.inventory.flashsale.order.entity.OrderRecord;
import com.inventory.flashsale.order.event.OrderCreatedEvent;
import com.inventory.flashsale.order.event.OrderEventPublisher;
import com.inventory.flashsale.order.repository.OrderItemRepository;
import com.inventory.flashsale.order.repository.OrderRepository;
import com.inventory.flashsale.product.entity.Product;
import com.inventory.flashsale.product.repository.ProductRepository;
import com.inventory.flashsale.rank.service.RankingService;
import com.inventory.flashsale.seckill.repository.SeckillActivityRepository;
import com.inventory.flashsale.seckill.support.SeckillRedisKeys;
import com.inventory.flashsale.stock.service.StockService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final int ORDER_STATUS_PENDING = 0;
    private static final int ORDER_STATUS_PAID = 1;
    private static final int ORDER_STATUS_CANCELLED = 2;
    private static final int ORDER_TYPE_NORMAL = 0;
    private static final int ORDER_TYPE_SECKILL = 1;

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final StockService stockService;
    private final OrderEventPublisher orderEventPublisher;
    private final RankingService rankingService;
    private final SeckillActivityRepository seckillActivityRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public OrderService(
        OrderRepository orderRepository,
        OrderItemRepository orderItemRepository,
        ProductRepository productRepository,
        StockService stockService,
        OrderEventPublisher orderEventPublisher,
        RankingService rankingService,
        SeckillActivityRepository seckillActivityRepository,
        StringRedisTemplate stringRedisTemplate
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.stockService = stockService;
        this.orderEventPublisher = orderEventPublisher;
        this.rankingService = rankingService;
        this.seckillActivityRepository = seckillActivityRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        validateDuplicateItems(request.items());

        Map<Long, Product> productMap = loadProducts(request.items());
        long totalPrice = 0L;

        for (CreateOrderItemRequest item : request.items()) {
            stockService.decreaseStockOrThrow(item.productId(), item.quantity());
            Product product = productMap.get(item.productId());
            totalPrice += product.getPrice() * item.quantity();
        }

        OrderRecord orderRecord = new OrderRecord();
        orderRecord.setUserId(userId);
        orderRecord.setOrderType(ORDER_TYPE_NORMAL);
        orderRecord.setSeckillActivityId(null);
        orderRecord.setStatus(ORDER_STATUS_PENDING);
        orderRecord.setTotalPrice(totalPrice);
        orderRecord.setCreatedTime(LocalDateTime.now());
        OrderRecord savedOrder = orderRepository.save(orderRecord);

        List<OrderItemRecord> orderItems = request.items().stream()
            .map(item -> {
                Product product = productMap.get(item.productId());
                OrderItemRecord orderItemRecord = new OrderItemRecord();
                orderItemRecord.setOrderId(savedOrder.getId());
                orderItemRecord.setProductId(item.productId());
                orderItemRecord.setQuantity(item.quantity());
                orderItemRecord.setPrice(product.getPrice());
                return orderItemRecord;
            })
            .toList();
        List<OrderItemRecord> savedOrderItems = orderItemRepository.saveAll(orderItems);

        publishOrderCreatedAfterCommit(savedOrder, savedOrderItems);
        return toOrderResponse(savedOrder, savedOrderItems);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(Long userId) {
        List<OrderRecord> orders = orderRepository.findByUserIdOrderByCreatedTimeDesc(userId);
        if (orders.isEmpty()) {
            return List.of();
        }

        Map<Long, List<OrderItemRecord>> itemMap = orderItemRepository.findByOrderIdIn(
                orders.stream().map(OrderRecord::getId).toList()
            )
            .stream()
            .collect(Collectors.groupingBy(OrderItemRecord::getOrderId));

        return orders.stream()
            .map(order -> toOrderResponse(order, itemMap.getOrDefault(order.getId(), List.of())))
            .toList();
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        OrderRecord orderRecord = orderRepository.findById(orderId)
            .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "订单不存在"));

        if (!orderRecord.getUserId().equals(userId)) {
            throw new BusinessException("ORDER_ACCESS_DENIED", "无权操作该订单");
        }
        if (orderRecord.getStatus() == ORDER_STATUS_CANCELLED) {
            throw new BusinessException("ORDER_ALREADY_CANCELLED", "订单已取消");
        }
        if (orderRecord.getStatus() == ORDER_STATUS_PAID) {
            throw new BusinessException("ORDER_ALREADY_PAID", "已支付订单不能取消");
        }

        List<OrderItemRecord> orderItems = orderItemRepository.findByOrderId(orderId);
        if (orderRecord.getOrderType() == ORDER_TYPE_SECKILL) {
            if (orderRecord.getSeckillActivityId() != null) {
                seckillActivityRepository.increaseStock(orderRecord.getSeckillActivityId());
                stringRedisTemplate.opsForValue().increment(SeckillRedisKeys.stockKey(orderRecord.getSeckillActivityId()));
                stringRedisTemplate.delete(SeckillRedisKeys.userKey(orderRecord.getSeckillActivityId(), userId));
                stringRedisTemplate.delete(SeckillRedisKeys.doneKey(orderRecord.getSeckillActivityId(), userId));
            }
        } else {
            for (OrderItemRecord orderItem : orderItems) {
                stockService.increaseStockOrThrow(orderItem.getProductId(), orderItem.getQuantity());
            }
        }

        for (OrderItemRecord orderItem : orderItems) {
            rankingService.decreasePurchase(orderItem.getProductId(), orderItem.getQuantity());
        }

        orderRecord.setStatus(ORDER_STATUS_CANCELLED);
        OrderRecord savedOrder = orderRepository.save(orderRecord);
        return toOrderResponse(savedOrder, orderItems);
    }

    private void validateDuplicateItems(List<CreateOrderItemRequest> items) {
        Set<Long> distinctProductIds = items.stream().map(CreateOrderItemRequest::productId).collect(Collectors.toSet());
        if (distinctProductIds.size() != items.size()) {
            throw new BusinessException("DUPLICATE_PRODUCT_ITEM", "订单中存在重复商品");
        }
    }

    private Map<Long, Product> loadProducts(List<CreateOrderItemRequest> items) {
        List<Long> productIds = items.stream().map(CreateOrderItemRequest::productId).toList();
        List<Product> products = productRepository.findAllById(productIds);
        if (products.size() != productIds.size()) {
            throw new BusinessException("PRODUCT_NOT_FOUND", "订单中存在不存在的商品");
        }

        Map<Long, Product> productMap = new HashMap<>();
        for (Product product : products) {
            productMap.put(product.getId(), product);
        }
        return productMap;
    }

    private void publishOrderCreatedAfterCommit(OrderRecord savedOrder, List<OrderItemRecord> orderItems) {
        OrderCreatedEvent event = new OrderCreatedEvent(
            savedOrder.getId(),
            savedOrder.getUserId(),
            savedOrder.getTotalPrice(),
            savedOrder.getCreatedTime()
        );
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (OrderItemRecord orderItem : orderItems) {
                    rankingService.increasePurchase(orderItem.getProductId(), orderItem.getQuantity());
                }
                orderEventPublisher.publishOrderCreated(event);
            }
        });
    }

    private OrderResponse toOrderResponse(OrderRecord orderRecord, List<OrderItemRecord> orderItems) {
        return new OrderResponse(
            orderRecord.getId(),
            orderRecord.getUserId(),
            orderRecord.getTotalPrice(),
            orderRecord.getOrderType(),
            orderRecord.getSeckillActivityId(),
            orderRecord.getStatus(),
            orderRecord.getCreatedTime(),
            orderItems.stream().map(this::toOrderItemResponse).toList()
        );
    }

    private OrderItemResponse toOrderItemResponse(OrderItemRecord orderItemRecord) {
        return new OrderItemResponse(
            orderItemRecord.getId(),
            orderItemRecord.getProductId(),
            orderItemRecord.getQuantity(),
            orderItemRecord.getPrice()
        );
    }
}
