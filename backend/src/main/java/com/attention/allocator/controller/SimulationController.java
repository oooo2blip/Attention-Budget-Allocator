package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.SimulationDTO;
import com.attention.allocator.service.MultiDaySimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulation")
@RequiredArgsConstructor
public class SimulationController {

    private final MultiDaySimulationService multiDaySimulationService;

    @PostMapping("/days")
    public ApiResponse<SimulationDTO.SimulationResult> simulateDays(
            @RequestBody SimulationDTO.SimulationRequest request) {
        SimulationDTO.SimulationResult result = multiDaySimulationService.simulateDays(request);
        return ApiResponse.success("多日模拟完成", result);
    }

    @GetMapping("/days/{days}")
    public ApiResponse<SimulationDTO.SimulationResult> simulateDaysSimple(
            @PathVariable int days,
            @RequestParam(required = false) Boolean useInertia) {
        SimulationDTO.SimulationRequest request = SimulationDTO.SimulationRequest.builder()
                .days(days)
                .useBehaviorInertia(useInertia != null ? useInertia : true)
                .build();
        SimulationDTO.SimulationResult result = multiDaySimulationService.simulateDays(request);
        return ApiResponse.success("多日模拟完成", result);
    }
}
