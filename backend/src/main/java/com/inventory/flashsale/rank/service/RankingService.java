package com.inventory.flashsale.rank.service;

import com.inventory.flashsale.product.entity.Product;
import com.inventory.flashsale.product.repository.ProductRepository;
import com.inventory.flashsale.rank.dto.ProductRankResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RankingService {

    private static final String PURCHASE_RANK_KEY = "rank:purchase";

    private final StringRedisTemplate stringRedisTemplate;
    private final ProductRepository productRepository;

    public RankingService(StringRedisTemplate stringRedisTemplate, ProductRepository productRepository) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.productRepository = productRepository;
    }

    public void increasePurchase(Long productId, int quantity) {
        stringRedisTemplate.opsForZSet().incrementScore(PURCHASE_RANK_KEY, String.valueOf(productId), quantity);
    }

    public void decreasePurchase(Long productId, int quantity) {
        Double score = stringRedisTemplate.opsForZSet().incrementScore(PURCHASE_RANK_KEY, String.valueOf(productId), -quantity);
        if (score != null && score <= 0D) {
            stringRedisTemplate.opsForZSet().remove(PURCHASE_RANK_KEY, String.valueOf(productId));
        }
    }

    public List<ProductRankResponse> top10() {
        Set<ZSetOperations.TypedTuple<String>> tuples =
            stringRedisTemplate.opsForZSet().reverseRangeWithScores(PURCHASE_RANK_KEY, 0, 9);
        if (tuples == null || tuples.isEmpty()) {
            return List.of();
        }

        List<Long> productIds = tuples.stream()
            .map(ZSetOperations.TypedTuple::getValue)
            .map(Long::parseLong)
            .toList();

        Map<Long, Product> productMap = productRepository.findAllById(productIds)
            .stream()
            .collect(Collectors.toMap(Product::getId, product -> product));

        return tuples.stream()
            .map(tuple -> {
                Long productId = Long.parseLong(tuple.getValue());
                Product product = productMap.get(productId);
                if (product == null) {
                    return null;
                }
                long score = tuple.getScore() == null ? 0L : tuple.getScore().longValue();
                return new ProductRankResponse(productId, product.getName(), score);
            })
            .filter(java.util.Objects::nonNull)
            .toList();
    }
}
