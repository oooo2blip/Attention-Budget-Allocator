package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.MultiPersonaComparisonDTO;
import com.attention.allocator.service.MultiPersonaComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comparison")
@RequiredArgsConstructor
public class MultiPersonaComparisonController {

    private final MultiPersonaComparisonService comparisonService;

    @PostMapping("/compare")
    public ApiResponse<MultiPersonaComparisonDTO> comparePersonas(
            @RequestBody MultiPersonaComparisonDTO.MultiPersonaCompareRequest request) {
        try {
            MultiPersonaComparisonDTO result = comparisonService.comparePersonas(request);
            return ApiResponse.success("对比计算完成", result);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
