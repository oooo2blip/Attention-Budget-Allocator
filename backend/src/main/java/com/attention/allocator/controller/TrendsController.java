package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.service.TrendAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trends")
@RequiredArgsConstructor
public class TrendsController {

    private final TrendAnalysisService trendAnalysisService;

    @GetMapping
    public ApiResponse<TrendAnalysisService.TrendAnalysisResult> getTrends() {
        return getTrendsByDays(7);
    }

    @GetMapping("/days/{days}")
    public ApiResponse<TrendAnalysisService.TrendAnalysisResult> getTrendsByDays(
            @PathVariable int days) {
        if (days <= 0) {
            days = 7;
        } else if (days > 90) {
            days = 90;
        }
        TrendAnalysisService.TrendAnalysisResult result = trendAnalysisService.analyzeTrends(days);
        return ApiResponse.success(result);
    }
}
