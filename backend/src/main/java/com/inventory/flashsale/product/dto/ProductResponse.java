package com.inventory.flashsale.product.dto;

import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    Long price,
    String description,
    Integer status,
    LocalDateTime createdTime
) {
}

