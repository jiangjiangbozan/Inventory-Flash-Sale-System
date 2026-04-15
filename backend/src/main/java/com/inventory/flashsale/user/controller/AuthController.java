package com.inventory.flashsale.user.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.user.dto.AuthTokenResponse;
import com.inventory.flashsale.user.dto.LoginRequest;
import com.inventory.flashsale.user.dto.RegisterRequest;
import com.inventory.flashsale.user.dto.UserRegistrationResponse;
import com.inventory.flashsale.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<UserRegistrationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }
}

