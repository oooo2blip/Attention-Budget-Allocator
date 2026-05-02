package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.AdvancedRecommendationDTO;
import com.attention.allocator.service.AdvancedRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations/advanced")
@RequiredArgsConstructor
public class AdvancedRecommendationController {

    private final AdvancedRecommendationService advancedRecommendationService;

    @GetMapping
    public ApiResponse<AdvancedRecommendationDTO.RecommendationsGroup> getAdvancedRecommendations() {
        AdvancedRecommendationDTO.RecommendationsGroup recommendations = 
                advancedRecommendationService.generateAdvancedRecommendations();
        return ApiResponse.success(recommendations);
    }
}
