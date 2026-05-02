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
public class OverloadWarningDTO {

    private LocalDate date;
    private Boolean isOverloaded;
    private String overloadLevel;
    private List<String> overloadReasons;
    private Double energyDrop;
    private Double growthLoss;
    private Double happinessDrop;
    private List<String> recoverySuggestions;
    private Integer estimatedRecoveryDays;
}
