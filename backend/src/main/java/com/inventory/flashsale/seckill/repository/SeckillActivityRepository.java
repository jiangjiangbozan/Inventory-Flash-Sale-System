package com.inventory.flashsale.seckill.repository;

import com.inventory.flashsale.seckill.entity.SeckillActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SeckillActivityRepository extends JpaRepository<SeckillActivity, Long> {

    List<SeckillActivity> findAllByOrderByStartTimeDesc();

    List<SeckillActivity> findByStatusInAndEndTimeAfter(List<Integer> statuses, LocalDateTime time);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update SeckillActivity a
           set a.stock = a.stock - 1
         where a.id = :activityId
           and a.stock > 0
        """)
    int decreaseStockIfAvailable(@Param("activityId") Long activityId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update SeckillActivity a
           set a.stock = a.stock + 1
         where a.id = :activityId
        """)
    int increaseStock(@Param("activityId") Long activityId);
}
