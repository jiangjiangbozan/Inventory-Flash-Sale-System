package com.inventory.flashsale.order.repository;

import com.inventory.flashsale.order.entity.OrderItemRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItemRecord, Long> {

    List<OrderItemRecord> findByOrderIdIn(Collection<Long> orderIds);

    List<OrderItemRecord> findByOrderId(Long orderId);
}

