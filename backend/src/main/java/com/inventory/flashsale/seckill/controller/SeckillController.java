package com.inventory.flashsale.seckill.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.seckill.dto.CreateSeckillActivityRequest;
import com.inventory.flashsale.seckill.dto.SeckillActivityResponse;
import com.inventory.flashsale.seckill.dto.SeckillSubmitResponse;
import com.inventory.flashsale.seckill.service.SeckillService;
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
@RequestMapping("/api/seckill")
public class SeckillController {

    private final SeckillService seckillService;
    private final AuthService authService;

    public SeckillController(SeckillService seckillService, AuthService authService) {
        this.seckillService = seckillService;
        this.authService = authService;
    }

    @PostMapping("/activities")
    public ApiResponse<SeckillActivityResponse> createActivity(@Valid @RequestBody CreateSeckillActivityRequest request) {
        return ApiResponse.success(seckillService.createActivity(request));
    }

    @GetMapping("/activities")
    public ApiResponse<List<SeckillActivityResponse>> listActivities() {
        return ApiResponse.success(seckillService.listActivities());
    }

    @PostMapping("/{activityId}")
    public ApiResponse<SeckillSubmitResponse> submit(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable Long activityId
    ) {
        Long userId = authService.extractUserId(jwt.getClaim("uid"));
        return ApiResponse.success(seckillService.submit(userId, activityId));
    }
}

