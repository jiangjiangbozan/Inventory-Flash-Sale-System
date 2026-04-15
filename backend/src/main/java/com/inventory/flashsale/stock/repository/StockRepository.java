package com.inventory.flashsale.stock.repository;

import com.inventory.flashsale.stock.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductId(Long productId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update Stock s
           set s.quantity = s.quantity + :quantity,
               s.version = s.version + 1
         where s.id = :stockId
           and s.version = :version
        """)
    int increaseQuantity(@Param("stockId") Long stockId, @Param("quantity") int quantity, @Param("version") int version);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update Stock s
           set s.quantity = s.quantity - :quantity,
               s.version = s.version + 1
         where s.id = :stockId
           and s.version = :version
           and s.quantity >= :quantity
        """)
    int decreaseQuantity(@Param("stockId") Long stockId, @Param("quantity") int quantity, @Param("version") int version);
}

