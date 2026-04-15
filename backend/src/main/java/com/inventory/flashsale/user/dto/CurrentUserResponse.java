package com.inventory.flashsale.user.dto;

import java.time.LocalDateTime;

public record CurrentUserResponse(
    Long userId,
    String username,
    LocalDateTime createdTime
) {
}

