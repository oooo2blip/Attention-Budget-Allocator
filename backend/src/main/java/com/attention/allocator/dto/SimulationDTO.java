package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SimulationDTO {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DailySimulationResult {
        private LocalDate date;
        private Integer totalAttention;
        private Integer usedAttention;
        private Double happinessValue;
        private Double growthValue;
        private Double wasteRate;
        private UserStateDTO initialState;
        private UserStateDTO finalState;
        private List<String> warnings;
        private Boolean isOverloaded;
        private String overloadReason;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SimulationRequest {
        private Integer days;
        private LocalDate startDate;
        private List<AllocationItemDTO> baseAllocations;
        private Boolean useBehaviorInertia;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SimulationResult {
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer totalDays;
        private List<DailySimulationResult> dailyResults;
        private UserStateDTO initialState;
        private UserStateDTO finalState;
        private Double totalHappiness;
        private Double totalGrowth;
        private Double avgWasteRate;
        private List<StateTrendDTO> stateTrends;
        private List<String> majorWarnings;
        private Map<String, Object> summary;
    }
}
