package com.attention.allocator.dto;

import com.attention.allocator.entity.DailyEnvironment;
import com.attention.allocator.enums.WorkloadLevel;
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
public class EnvironmentDTO {

    private Long id;
    private LocalDate date;
    private WorkloadLevel workload;
    private String workloadName;
    private String workloadIcon;
    private Double moodBase;
    private Double interruption;
    private Double sleepQuality;
    private List<EnvironmentEffect> effects;
    private List<String> descriptions;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EnvironmentEffect {
        private String type;
        private String description;
        private Double value;
        private String icon;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateEnvironmentDTO {
        private LocalDate date;
        private WorkloadLevel workload;
        private Double moodBase;
        private Double interruption;
        private Double sleepQuality;
        private Boolean random;
    }

    public static EnvironmentDTO fromEntity(DailyEnvironment env) {
        return EnvironmentDTO.builder()
                .id(env.getId())
                .date(env.getDate())
                .workload(env.getWorkload())
                .workloadName(env.getWorkload().getDisplayName())
                .workloadIcon(env.getWorkload().getIcon())
                .moodBase(env.getMoodBase())
                .interruption(env.getInterruption())
                .sleepQuality(env.getSleepQuality())
                .effects(buildEffects(env))
                .descriptions(buildDescriptions(env))
                .build();
    }

    private static List<EnvironmentEffect> buildEffects(DailyEnvironment env) {
        return List.of(
                EnvironmentEffect.builder()
                        .type("energy_consumption")
                        .description("精力消耗系数")
                        .value(env.getWorkload().getEnergyConsumptionMultiplier())
                        .icon("⚡")
                        .build(),
                EnvironmentEffect.builder()
                        .type("focus_reduction")
                        .description("专注度降低")
                        .value(env.getFocusReductionFromInterruption())
                        .icon("🎯")
                        .build(),
                EnvironmentEffect.builder()
                        .type("recovery_rate")
                        .description("恢复系数")
                        .value(env.getRecoveryMultiplierFromSleep())
                        .icon("😴")
                        .build(),
                EnvironmentEffect.builder()
                        .type("happiness_modifier")
                        .description("心情偏移")
                        .value(env.getHappinessModifier())
                        .icon("😊")
                        .build(),
                EnvironmentEffect.builder()
                        .type("burnout_multiplier")
                        .description("倦怠增长系数")
                        .value(env.getWorkload().getBurnoutIncreaseMultiplier())
                        .icon("🔥")
                        .build()
        );
    }

    private static List<String> buildDescriptions(DailyEnvironment env) {
        return List.of(
                env.getWorkloadDescription(),
                env.getInterruptionDescription(),
                env.getSleepDescription(),
                env.getMoodDescription()
        );
    }
}
