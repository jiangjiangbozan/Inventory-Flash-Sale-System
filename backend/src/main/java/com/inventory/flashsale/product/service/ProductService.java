package com.inventory.flashsale.product.service;

import com.inventory.flashsale.common.api.PageResponse;
import com.inventory.flashsale.common.exception.BusinessException;
import com.inventory.flashsale.infra.redis.RedisCacheService;
import com.inventory.flashsale.product.dto.CreateProductRequest;
import com.inventory.flashsale.product.dto.ProductResponse;
import com.inventory.flashsale.product.dto.UpdateProductRequest;
import com.inventory.flashsale.product.entity.Product;
import com.inventory.flashsale.product.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private static final Duration PRODUCT_CACHE_TTL = Duration.ofMinutes(10);
    private static final String PRODUCT_DETAIL_KEY_PREFIX = "product:detail:";
    private static final String PRODUCT_LIST_KEY_PREFIX = "product:list";

    private final ProductRepository productRepository;
    private final RedisCacheService redisCacheService;

    public ProductService(ProductRepository productRepository, RedisCacheService redisCacheService) {
        this.productRepository = productRepository;
        this.redisCacheService = redisCacheService;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Product product = new Product();
        product.setName(request.name().trim());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setStatus(request.status());
        product.setCreatedTime(LocalDateTime.now());
        Product savedProduct = productRepository.save(product);
        invalidateProductCache(savedProduct.getId());
        return toResponse(savedProduct);
    }

    @Transactional
    public ProductResponse update(Long productId, UpdateProductRequest request) {
        Product product = getProductEntity(productId);
        product.setName(request.name().trim());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setStatus(request.status());
        Product savedProduct = productRepository.save(product);
        invalidateProductCache(productId);
        return toResponse(savedProduct);
    }

    @Transactional
    public void delete(Long productId) {
        Product product = getProductEntity(productId);
        productRepository.delete(product);
        invalidateProductCache(productId);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long productId) {
        String cacheKey = buildProductDetailKey(productId);
        return redisCacheService.get(cacheKey, ProductResponse.class)
            .orElseGet(() -> {
                ProductResponse response = toResponse(getProductEntity(productId));
                redisCacheService.set(cacheKey, response, PRODUCT_CACHE_TTL);
                return response;
            });
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getProducts(int page, int size, String keyword) {
        String cacheKey = buildProductListKey(page, size, keyword);
        return redisCacheService.get(cacheKey, ProductPageCacheValue.class)
            .map(ProductPageCacheValue::toPageResponse)
            .orElseGet(() -> {
                Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
                Page<Product> productPage = productRepository.findAll((root, query, criteriaBuilder) -> {
                    List<Predicate> predicates = new ArrayList<>();
                    if (StringUtils.hasText(keyword)) {
                        predicates.add(criteriaBuilder.like(root.get("name"), "%" + keyword.trim() + "%"));
                    }
                    return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
                }, pageable);

                PageResponse<ProductResponse> response = new PageResponse<>(
                    productPage.getContent().stream().map(this::toResponse).toList(),
                    productPage.getNumber(),
                    productPage.getSize(),
                    productPage.getTotalElements(),
                    productPage.getTotalPages()
                );
                redisCacheService.set(cacheKey, ProductPageCacheValue.from(response), PRODUCT_CACHE_TTL);
                return response;
            });
    }

    private Product getProductEntity(Long productId) {
        return productRepository.findById(productId)
            .orElseThrow(() -> new BusinessException("PRODUCT_NOT_FOUND", "商品不存在"));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getDescription(),
            product.getStatus(),
            product.getCreatedTime()
        );
    }

    private void invalidateProductCache(Long productId) {
        redisCacheService.delete(buildProductDetailKey(productId));
        redisCacheService.deleteByPattern(PRODUCT_LIST_KEY_PREFIX + "*");
    }

    private String buildProductDetailKey(Long productId) {
        return PRODUCT_DETAIL_KEY_PREFIX + productId;
    }

    private String buildProductListKey(int page, int size, String keyword) {
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : "all";
        return PRODUCT_LIST_KEY_PREFIX + ":" + page + ":" + size + ":" + normalizedKeyword;
    }

    private record ProductPageCacheValue(
        List<ProductResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages
    ) {
        private static ProductPageCacheValue from(PageResponse<ProductResponse> response) {
            return new ProductPageCacheValue(
                response.items(),
                response.page(),
                response.size(),
                response.totalElements(),
                response.totalPages()
            );
        }

        private PageResponse<ProductResponse> toPageResponse() {
            return new PageResponse<>(items, page, size, totalElements, totalPages);
        }
    }
}

