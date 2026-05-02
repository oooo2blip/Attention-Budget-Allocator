package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExplanationDTO {

    private String metricName;
    private String metricDisplayName;
    private Double finalValue;
    private Double baseValue;
    private String icon;
    private List<ExplanationFactor> factors;
    private String summary;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExplanationFactor {
        private String factorType;
        private String factorName;
        private String description;
        private Double impact;
        private String impactDirection;
        private Double impactPercentage;
        private String source;
        private List<String> details;

        public static ExplanationFactor positive(String type, String name, String desc, Double impact, String source) {
            return ExplanationFactor.builder()
                    .factorType(type)
                    .factorName(name)
                    .description(desc)
                    .impact(impact)
                    .impactDirection("positive")
                    .impactPercentage(calculatePercentage(impact))
                    .source(source)
                    .details(new ArrayList<>())
                    .build();
        }

        public static ExplanationFactor negative(String type, String name, String desc, Double impact, String source) {
            return ExplanationFactor.builder()
                    .factorType(type)
                    .factorName(name)
                    .description(desc)
                    .impact(impact)
                    .impactDirection("negative")
                    .impactPercentage(calculatePercentage(impact))
                    .source(source)
                    .details(new ArrayList<>())
                    .build();
        }

        public static ExplanationFactor neutral(String type, String name, String desc, String source) {
            return ExplanationFactor.builder()
                    .factorType(type)
                    .factorName(name)
                    .description(desc)
                    .impact(0.0)
                    .impactDirection("neutral")
                    .impactPercentage(0.0)
                    .source(source)
                    .details(new ArrayList<>())
                    .build();
        }

        private static Double calculatePercentage(Double impact) {
            if (impact == null || Math.abs(impact) < 0.001) return 0.0;
            return Math.round(Math.abs(impact) * 100.0) / 100.0;
        }
    }

    public static enum FactorType {
        PERSONA("人格特质"),
        ENVIRONMENT("环境因素"),
        TASK_TYPE("任务类型"),
        REWARD_TYPE("奖励类型"),
        STATE("当前状态"),
        ALLOCATION("分配策略"),
        INERTIA("行为惯性"),
        DYNAMIC_VALUE("动态价值");

        private final String displayName;

        FactorType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public static enum MetricType {
        HAPPINESS("快乐值", "😊"),
        GROWTH("成长值", "📈"),
        ENERGY("精力", "⚡"),
        FOCUS("专注度", "🎯"),
        BURNOUT("倦怠值", "🔥"),
        WASTE_RATE("浪费率", "⚠️");

        private final String displayName;
        private final String icon;

        MetricType(String displayName, String icon) {
            this.displayName = displayName;
            this.icon = icon;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getIcon() {
            return icon;
        }
    }
}
