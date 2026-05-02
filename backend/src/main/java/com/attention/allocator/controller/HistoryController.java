package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.entity.DailyResult;
import com.attention.allocator.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    public ApiResponse<List<DailyResult>> getAllHistory() {
        List<DailyResult> results = historyService.getAllHistory();
        return ApiResponse.success(results);
    }

    @GetMapping("/recent/{days}")
    public ApiResponse<List<DailyResult>> getRecentHistory(@PathVariable int days) {
        List<DailyResult> results = historyService.getRecentHistory(days);
        return ApiResponse.success(results);
    }

    @GetMapping("/date/{date}")
    public ApiResponse<DailyResult> getByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return historyService.getDailyResultByDate(date)
                .map(result -> ApiResponse.success(result))
                .orElse(ApiResponse.error("该日期没有记录"));
    }

    @GetMapping("/range")
    public ApiResponse<List<DailyResult>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyResult> results = historyService.getHistoryByDateRange(startDate, endDate);
        return ApiResponse.success(results);
    }

    @DeleteMapping("/date/{date}")
    public ApiResponse<Void> deleteByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        historyService.deleteHistoryByDate(date);
        return ApiResponse.success("记录已删除", null);
    }
}
