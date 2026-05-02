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
public class RecommendationDTO {

    private String category;
    private String title;
    private String description;
    private String severity;
    private List<String> suggestions;
    private Double currentValue;
    private Double threshold;
    private String icon;
}
