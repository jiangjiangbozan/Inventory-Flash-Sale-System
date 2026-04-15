package com.inventory.flashsale.rank.controller;

import com.inventory.flashsale.common.api.ApiResponse;
import com.inventory.flashsale.rank.dto.ProductRankResponse;
import com.inventory.flashsale.rank.service.RankingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rank")
public class RankController {

    private final RankingService rankingService;

    public RankController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/top10")
    public ApiResponse<List<ProductRankResponse>> top10() {
        return ApiResponse.success(rankingService.top10());
    }
}
