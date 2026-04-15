package com.inventory.flashsale.product.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.common.api.PageResponse;
import com.inventory.flashsale.product.dto.CreateProductRequest;
import com.inventory.flashsale.product.dto.ProductResponse;
import com.inventory.flashsale.product.dto.UpdateProductRequest;
import com.inventory.flashsale.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ApiResponse<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        return ApiResponse.success(productService.create(request));
    }

    @PutMapping("/{productId}")
    public ApiResponse<ProductResponse> update(
        @PathVariable Long productId,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        return ApiResponse.success(productService.update(productId, request));
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> delete(@PathVariable Long productId) {
        productService.delete(productId);
        return ApiResponse.success(null);
    }

    @GetMapping("/{productId}")
    public ApiResponse<ProductResponse> detail(@PathVariable Long productId) {
        return ApiResponse.success(productService.getProduct(productId));
    }

    @GetMapping
    public ApiResponse<PageResponse<ProductResponse>> list(
        @RequestParam(defaultValue = "0") @Min(value = 0, message = "页码不能小于0") int page,
        @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页数量不能小于1") @Max(value = 100, message = "每页数量不能超过100") int size,
        @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.success(productService.getProducts(page, size, keyword));
    }
}

