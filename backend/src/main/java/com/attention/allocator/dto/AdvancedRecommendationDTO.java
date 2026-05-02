package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdvancedRecommendationDTO {

    private String type;
    private String category;
    private String title;
    private String description;
    private String severity;
    private List<String> suggestions;
    private String icon;
    private Double currentValue;
    private Double threshold;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RecommendationsGroup {
        private List<AdvancedRecommendationDTO> shortTermRecommendations;
        private List<AdvancedRecommendationDTO> longTermRecommendations;
        private String summary;
        private Integer urgentCount;
        private Integer warningCount;
        private Integer infoCount;
    }
}
