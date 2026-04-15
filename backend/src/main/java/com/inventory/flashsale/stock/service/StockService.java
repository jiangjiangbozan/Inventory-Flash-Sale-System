package com.inventory.flashsale.stock.service;

import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.product.repository.ProductRepository;
import com.inventory.flashsale.stock.dto.CreateStockRequest;
import com.inventory.flashsale.stock.dto.StockAdjustRequest;
import com.inventory.flashsale.stock.dto.StockResponse;
import com.inventory.flashsale.stock.entity.Stock;
import com.inventory.flashsale.stock.repository.StockRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private static final int OPTIMISTIC_LOCK_RETRY_TIMES = 3;

    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final EntityManager entityManager;

    public StockService(StockRepository stockRepository, ProductRepository productRepository, EntityManager entityManager) {
        this.stockRepository = stockRepository;
        this.productRepository = productRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public StockResponse create(CreateStockRequest request) {
        if (!productRepository.existsById(request.productId())) {
            throw new BusinessException("PRODUCT_NOT_FOUND", "商品不存在");
        }
        if (stockRepository.findByProductId(request.productId()).isPresent()) {
            throw new BusinessException("STOCK_ALREADY_EXISTS", "该商品库存已存在");
        }

        Stock stock = new Stock();
        stock.setProductId(request.productId());
        stock.setQuantity(request.quantity());
        stock.setVersion(0);
        return toResponse(stockRepository.save(stock));
    }

    @Transactional(readOnly = true)
    public StockResponse getByProductId(Long productId) {
        return toResponse(getStockEntity(productId));
    }

    @Transactional
    public StockResponse increase(Long productId, StockAdjustRequest request) {
        Stock updatedStock = adjustStock(productId, request.quantity(), true);
        return toResponse(updatedStock);
    }

    @Transactional
    public StockResponse decrease(Long productId, StockAdjustRequest request) {
        Stock updatedStock = adjustStock(productId, request.quantity(), false);
        return toResponse(updatedStock);
    }

    @Transactional
    public void decreaseStockOrThrow(Long productId, int quantity) {
        adjustStock(productId, quantity, false);
    }

    @Transactional
    public void increaseStockOrThrow(Long productId, int quantity) {
        adjustStock(productId, quantity, true);
    }

    private Stock adjustStock(Long productId, int quantity, boolean increase) {
        for (int attempt = 0; attempt < OPTIMISTIC_LOCK_RETRY_TIMES; attempt++) {
            Stock stock = getStockEntity(productId);
            int updatedRows = increase
                ? stockRepository.increaseQuantity(stock.getId(), quantity, stock.getVersion())
                : stockRepository.decreaseQuantity(stock.getId(), quantity, stock.getVersion());

            if (updatedRows == 1) {
                entityManager.clear();
                return getStockEntity(productId);
            }

            entityManager.clear();
        }

        if (!increase) {
            Stock stock = getStockEntity(productId);
            if (stock.getQuantity() < quantity) {
                throw new BusinessException("INSUFFICIENT_STOCK", "库存不足");
            }
        }
        throw new BusinessException("STOCK_CONFLICT", "库存更新冲突，请重试");
    }

    private Stock getStockEntity(Long productId) {
        return stockRepository.findByProductId(productId)
            .orElseThrow(() -> new BusinessException("STOCK_NOT_FOUND", "库存不存在"));
    }

    private StockResponse toResponse(Stock stock) {
        return new StockResponse(stock.getId(), stock.getProductId(), stock.getQuantity(), stock.getVersion());
    }
}

