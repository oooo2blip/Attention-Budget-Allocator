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
public class BehaviorInertiaDTO {

    private String taskType;
    private String taskTypeName;
    private Double weight;
    private Integer consecutiveDays;
    private LocalDate lastActiveDate;
    private Double inertiaBonus;
    private Double resistanceToChange;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InertiaAnalysis {
        private List<BehaviorInertiaDTO> inertias;
        private String dominantBehavior;
        private Double dominantBehaviorWeight;
        private Map<String, Double> typeDistribution;
        private List<String> suggestions;
    }
}
