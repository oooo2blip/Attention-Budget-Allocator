package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AllocationResultDTO {

    private LocalDate date;
    private Integer totalAttention;
    private Integer usedAttention;
    private Integer remainingAttention;
    private Boolean isOverdraft;
    private Double happinessValue;
    private Double growthValue;
    private Double wasteRate;
    private List<TaskAllocationDetail> taskDetails;
    private List<String> warnings;
    private ResultExplanations explanations;
    private Long usedPersonaId;
    private String usedPersonaName;
    private EnvironmentDTO environment;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TaskAllocationDetail {
        private Long taskId;
        private String taskName;
        private String taskType;
        private String rewardType;
        private Integer allocatedAmount;
        private Double happinessContribution;
        private Double growthContribution;
        private Boolean isLowValue;
        private Double dynamicValueFactor;
        private ExplanationDTO taskExplanation;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ResultExplanations {
        private ExplanationDTO happinessExplanation;
        private ExplanationDTO growthExplanation;
        private ExplanationDTO burnoutExplanation;
        private List<String> overallSummary;
    }
}
