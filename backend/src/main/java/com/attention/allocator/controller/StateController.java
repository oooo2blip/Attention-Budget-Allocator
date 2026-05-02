package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.StateTrendDTO;
import com.attention.allocator.dto.UserStateDTO;
import com.attention.allocator.service.StateService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/states")
@RequiredArgsConstructor
public class StateController {

    private final StateService stateService;

    @GetMapping("/current")
    public ApiResponse<UserStateDTO> getCurrentState() {
        UserStateDTO state = stateService.getCurrentState();
        return ApiResponse.success(state);
    }

    @GetMapping("/date/{date}")
    public ApiResponse<UserStateDTO> getStateByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        UserStateDTO state = stateService.getStateByDate(date);
        return ApiResponse.success(state);
    }

    @GetMapping("/trends")
    public ApiResponse<List<StateTrendDTO>> getStateTrends(
            @RequestParam(defaultValue = "7") int days) {
        List<StateTrendDTO> trends = stateService.getStateTrends(days);
        return ApiResponse.success(trends);
    }

    @GetMapping("/trends/analysis")
    public ApiResponse<StateTrendDTO.StateTrendAnalysis> getStateTrendAnalysis(
            @RequestParam(defaultValue = "14") int days) {
        StateTrendDTO.StateTrendAnalysis analysis = stateService.analyzeStateTrends(days);
        return ApiResponse.success(analysis);
    }
}
