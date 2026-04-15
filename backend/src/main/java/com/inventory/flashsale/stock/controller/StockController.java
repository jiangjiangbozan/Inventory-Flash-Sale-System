package com.inventory.flashsale.stock.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.stock.dto.CreateStockRequest;
import com.inventory.flashsale.stock.dto.StockAdjustRequest;
import com.inventory.flashsale.stock.dto.StockResponse;
import com.inventory.flashsale.stock.service.StockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    public ApiResponse<StockResponse> create(@Valid @RequestBody CreateStockRequest request) {
        return ApiResponse.success(stockService.create(request));
    }

    @GetMapping("/{productId}")
    public ApiResponse<StockResponse> detail(@PathVariable Long productId) {
        return ApiResponse.success(stockService.getByProductId(productId));
    }

    @PostMapping("/{productId}/increase")
    public ApiResponse<StockResponse> increase(
        @PathVariable Long productId,
        @Valid @RequestBody StockAdjustRequest request
    ) {
        return ApiResponse.success(stockService.increase(productId, request));
    }

    @PostMapping("/{productId}/decrease")
    public ApiResponse<StockResponse> decrease(
        @PathVariable Long productId,
        @Valid @RequestBody StockAdjustRequest request
    ) {
        return ApiResponse.success(stockService.decrease(productId, request));
    }
}
