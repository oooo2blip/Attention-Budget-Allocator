package com.attention.allocator.controller;

import com.attention.allocator.dto.AllocationRequestDTO;
import com.attention.allocator.dto.AllocationResultDTO;
import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.service.AllocationCalculatorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/allocation")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationCalculatorService allocationCalculatorService;

    @PostMapping("/simulate")
    public ApiResponse<AllocationResultDTO> simulateAllocation(
            @Valid @RequestBody AllocationRequestDTO request) {
        AllocationResultDTO result = allocationCalculatorService.simulateAllocation(request);
        return ApiResponse.success(result);
    }

    @PostMapping("/save")
    public ApiResponse<AllocationResultDTO> saveAllocation(
            @Valid @RequestBody AllocationRequestDTO request) {
        AllocationResultDTO result = allocationCalculatorService.saveAndCalculateAllocation(request);
        return ApiResponse.success("分配已保存", result);
    }
}
