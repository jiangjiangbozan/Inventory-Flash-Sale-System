package com.inventory.flashsale.user.dto;

import java.time.Instant;

public record AuthTokenResponse(
    Long userId,
    String username,
    String token,
    Instant expiresAt
) {
}

