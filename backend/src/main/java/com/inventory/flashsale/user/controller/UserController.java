package com.inventory.flashsale.user.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.user.dto.CurrentUserResponse;
import com.inventory.flashsale.user.service.AuthService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public ApiResponse<CurrentUserResponse> currentUser(@AuthenticationPrincipal Jwt jwt) {
        Long userId = authService.extractUserId(jwt.getClaim("uid"));
        return ApiResponse.success(authService.getCurrentUser(userId));
    }
}
