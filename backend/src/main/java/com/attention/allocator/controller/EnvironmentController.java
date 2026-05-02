package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.EnvironmentDTO;
import com.attention.allocator.service.EnvironmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/environments")
@RequiredArgsConstructor
public class EnvironmentController {

    private final EnvironmentService environmentService;

    @GetMapping("/today")
    public ApiResponse<EnvironmentDTO> getTodayEnvironment() {
        EnvironmentDTO env = environmentService.getTodayEnvironment();
        return ApiResponse.success(env);
    }

    @GetMapping("/date/{date}")
    public ApiResponse<EnvironmentDTO> getEnvironmentByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        EnvironmentDTO env = environmentService.getEnvironmentByDate(date);
        return ApiResponse.success(env);
    }

    @GetMapping("/range")
    public ApiResponse<List<EnvironmentDTO>> getEnvironmentsInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EnvironmentDTO> envs = environmentService.getEnvironmentsBetween(startDate, endDate);
        return ApiResponse.success(envs);
    }

    @PostMapping
    public ApiResponse<EnvironmentDTO> createOrUpdateEnvironment(
            @RequestBody EnvironmentDTO.CreateEnvironmentDTO dto) {
        EnvironmentDTO env = environmentService.createOrUpdateEnvironment(dto);
        return ApiResponse.success("环境设置已保存", env);
    }

    @PostMapping("/generate-weekly")
    public ApiResponse<Void> generateWeeklyEnvironments() {
        environmentService.generateWeeklyEnvironments();
        return ApiResponse.success("本周环境已生成", null);
    }

    @GetMapping("/effects/today")
    public ApiResponse<EnvironmentDTO> getTodayEffects() {
        EnvironmentDTO env = environmentService.getTodayEnvironment();
        return ApiResponse.success(env);
    }
}
