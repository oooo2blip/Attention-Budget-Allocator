package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.BehaviorInertiaDTO;
import com.attention.allocator.service.BehaviorInertiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inertia")
@RequiredArgsConstructor
public class BehaviorInertiaController {

    private final BehaviorInertiaService behaviorInertiaService;

    @GetMapping("/analysis")
    public ApiResponse<BehaviorInertiaDTO.InertiaAnalysis> getInertiaAnalysis() {
        BehaviorInertiaDTO.InertiaAnalysis analysis = behaviorInertiaService.getInertiaAnalysis();
        return ApiResponse.success(analysis);
    }
}
