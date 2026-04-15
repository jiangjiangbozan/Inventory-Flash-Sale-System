package com.inventory.flashsale.order.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.order.dto.CreateOrderRequest;
import com.inventory.flashsale.order.dto.OrderResponse;
import com.inventory.flashsale.order.service.OrderService;
import com.inventory.flashsale.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(
        @AuthenticationPrincipal Jwt jwt,
        @Valid @RequestBody CreateOrderRequest request
    ) {
        Long userId = authService.extractUserId(jwt.getClaim("uid"));
        return ApiResponse.success(orderService.createOrder(userId, request));
    }

    @GetMapping
    public ApiResponse<List<OrderResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        Long userId = authService.extractUserId(jwt.getClaim("uid"));
        return ApiResponse.success(orderService.listOrders(userId));
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<OrderResponse> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        Long userId = authService.extractUserId(jwt.getClaim("uid"));
        return ApiResponse.success(orderService.cancelOrder(userId, orderId));
    }
}
