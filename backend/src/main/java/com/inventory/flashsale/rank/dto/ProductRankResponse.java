package com.inventory.flashsale.rank.dto;

public record ProductRankResponse(
    Long productId,
    String productName,
    long purchaseCount
) {
}

