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
public class StateTrendDTO {

    private LocalDate date;
    private Double energy;
    private Double focus;
    private Double burnout;
    private Double discipline;
    private Double energyDelta;
    private Double focusDelta;
    private Double burnoutDelta;
    private Double disciplineDelta;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StateTrendAnalysis {
        private List<StateTrendDTO> trends;
        private Double avgEnergy;
        private Double avgFocus;
        private Double avgBurnout;
        private Double avgDiscipline;
        private String energyTrend;
        private String focusTrend;
        private String burnoutTrend;
        private String disciplineTrend;
        private Boolean hasRisingBurnoutRisk;
        private Boolean hasFallingGrowthRisk;
    }
}
