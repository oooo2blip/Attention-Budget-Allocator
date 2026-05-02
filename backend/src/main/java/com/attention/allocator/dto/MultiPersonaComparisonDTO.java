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
public class MultiPersonaComparisonDTO {

    private LocalDate date;
    private List<PersonaAllocationResult> results;
    private ComparisonSummary summary;
    private List<AllocationItemDTO> originalAllocations;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PersonaAllocationResult {
        private Long personaId;
        private String personaName;
        private PersonaDTO persona;
        private AllocationResultDTO allocationResult;
        private Double happinessValue;
        private Double growthValue;
        private Double burnoutChange;
        private Double wasteRate;
        private Integer totalAttention;
        private Integer usedAttention;
        private List<String> keyDifferences;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComparisonSummary {
        private String highestHappinessPersona;
        private Double highestHappinessValue;
        private String highestGrowthPersona;
        private Double highestGrowthValue;
        private String lowestBurnoutPersona;
        private Double lowestBurnoutValue;
        private String mostEfficientPersona;
        private Double bestWasteRate;
        private List<ComparisonInsight> insights;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ComparisonInsight {
        private String type;
        private String title;
        private String description;
        private String affectedPersona;
        private String impact;
        private String suggestion;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MultiPersonaCompareRequest {
        private List<Long> personaIds;
        private LocalDate date;
        private List<AllocationItemDTO> allocations;
        private Boolean generateExplanations;
    }
}
