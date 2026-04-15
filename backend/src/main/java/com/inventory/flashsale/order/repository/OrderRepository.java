package com.inventory.flashsale.order.repository;

import com.inventory.flashsale.order.entity.OrderRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderRecord, Long> {

    List<OrderRecord> findByUserIdOrderByCreatedTimeDesc(Long userId);
}

