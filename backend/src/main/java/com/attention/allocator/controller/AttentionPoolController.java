package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.AttentionPoolConfigDTO;
import com.attention.allocator.entity.AttentionPool;
import com.attention.allocator.service.AttentionPoolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/pool")
@RequiredArgsConstructor
public class AttentionPoolController {

    private final AttentionPoolService attentionPoolService;

    @GetMapping("/today")
    public ApiResponse<AttentionPool> getTodayPool() {
        AttentionPool pool = attentionPoolService.getOrCreatePoolForToday();
        return ApiResponse.success(pool);
    }

    @GetMapping("/date/{date}")
    public ApiResponse<AttentionPool> getPoolByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        AttentionPool pool = attentionPoolService.getOrCreatePoolForDate(date);
        return ApiResponse.success(pool);
    }

    @PutMapping("/today")
    public ApiResponse<AttentionPool> updateTodayPool(@Valid @RequestBody AttentionPoolConfigDTO config) {
        AttentionPool pool = attentionPoolService.updatePoolConfig(config);
        return ApiResponse.success("注意力池配置已更新", pool);
    }

    @PutMapping("/date/{date}")
    public ApiResponse<AttentionPool> updatePoolByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody AttentionPoolConfigDTO config) {
        AttentionPool pool = attentionPoolService.updatePoolConfigForDate(date, config);
        return ApiResponse.success("注意力池配置已更新", pool);
    }
}
