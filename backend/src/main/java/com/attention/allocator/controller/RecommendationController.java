package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.RecommendationDTO;
import com.attention.allocator.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    public ApiResponse<List<RecommendationDTO>> getRecommendations() {
        List<RecommendationDTO> recommendations = recommendationService.generateRecommendations();
        return ApiResponse.success(recommendations);
    }
}
