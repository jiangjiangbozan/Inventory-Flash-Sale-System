package com.inventory.flashsale.user.dto;

import java.time.LocalDateTime;

public record UserRegistrationResponse(
    Long userId,
    String username,
    LocalDateTime createdTime
) {
}

