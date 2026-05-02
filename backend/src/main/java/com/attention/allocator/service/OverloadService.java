package com.attention.allocator.service;

import com.attention.allocator.dto.OverloadWarningDTO;
import com.attention.allocator.entity.UserState;
import com.attention.allocator.enums.TaskType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OverloadService {

    private static final int OVERLOAD_THRESHOLD_ATTENTION = 120;
    private static final double OVERLOAD_THRESHOLD_LOW_VALUE_RATIO = 0.6;
    private static final int OVERLOAD_THRESHOLD_CONSECUTIVE_OVERTIME = 3;
    private static final double OVERLOAD_THRESHOLD_BURNOUT = 70;
    private static final double OVERLOAD_THRESHOLD_LOW_ENERGY = 30;

    private static final double ENERGY_DROP_OVERLOAD = 25;
    private static final double HAPPINESS_DROP_OVERLOAD = 15;
    private static final double GROWTH_MULTIPLIER_OVERLOAD = 0.0;

    public OverloadCheckResult checkOverload(int totalAttention,
                                               int usedAttention,
                                               double lowValueRatio,
                                               UserState currentState,
                                               int consecutiveOvertimeDays,
                                               Map<TaskType, Integer> typeAllocation) {
        List<String> overloadReasons = new ArrayList<>();
        String overloadLevel = "none";
        boolean isOverloaded = false;

        if (usedAttention > OVERLOAD_THRESHOLD_ATTENTION) {
            overloadReasons.add(String.format(
                "注意力消耗过度：已使用%d点，超过阈值%d点",
                usedAttention, OVERLOAD_THRESHOLD_ATTENTION
            ));
            overloadLevel = "moderate";
        }

        if (lowValueRatio > OVERLOAD_THRESHOLD_LOW_VALUE_RATIO) {
            overloadReasons.add(String.format(
                "低价值活动占比过高：%.1f%%，超过阈值%.0f%%",
                lowValueRatio * 100, OVERLOAD_THRESHOLD_LOW_VALUE_RATIO * 100
            ));
            if ("none".equals(overloadLevel)) {
                overloadLevel = "mild";
            }
        }

        if (consecutiveOvertimeDays >= OVERLOAD_THRESHOLD_CONSECUTIVE_OVERTIME) {
            overloadReasons.add(String.format(
                "已连续%d天超负荷工作",
                consecutiveOvertimeDays
            ));
            overloadLevel = "severe";
        }

        if (currentState.getBurnout() >= OVERLOAD_THRESHOLD_BURNOUT) {
            overloadReasons.add(String.format(
                "倦怠值过高：%.1f，超过阈值%.0f",
                currentState.getBurnout(), OVERLOAD_THRESHOLD_BURNOUT
            ));
            overloadLevel = "severe";
        }

        if (currentState.getEnergy() <= OVERLOAD_THRESHOLD_LOW_ENERGY && usedAttention > 80) {
            overloadReasons.add("精力不足但仍在高强度消耗，可能导致崩溃");
            overloadLevel = "severe";
        }

        isOverloaded = !overloadReasons.isEmpty();

        if (isOverloaded && "none".equals(overloadLevel)) {
            overloadLevel = "mild";
        }

        return OverloadCheckResult.builder()
                .isOverloaded(isOverloaded)
                .overloadLevel(overloadLevel)
                .overloadReasons(overloadReasons)
                .energyDrop(calculateEnergyDrop(overloadLevel))
                .growthMultiplier(calculateGrowthMultiplier(overloadLevel))
                .happinessDrop(calculateHappinessDrop(overloadLevel))
                .build();
    }

    public OverloadWarningDTO generateWarning(OverloadCheckResult result, LocalDate date) {
        if (!result.isOverloaded()) {
            return OverloadWarningDTO.builder()
                    .date(date)
                    .isOverloaded(false)
                    .overloadLevel("none")
                    .overloadReasons(new ArrayList<>())
                    .energyDrop(0.0)
                    .growthLoss(0.0)
                    .happinessDrop(0.0)
                    .recoverySuggestions(new ArrayList<>())
                    .estimatedRecoveryDays(0)
                    .build();
        }

        List<String> recoverySuggestions = generateRecoverySuggestions(result);
        int recoveryDays = estimateRecoveryDays(result.getOverloadLevel());

        return OverloadWarningDTO.builder()
                .date(date)
                .isOverloaded(true)
                .overloadLevel(result.getOverloadLevel())
                .overloadReasons(result.getOverloadReasons())
                .energyDrop(result.getEnergyDrop())
                .growthLoss(100 * (1 - result.getGrowthMultiplier()))
                .happinessDrop(result.getHappinessDrop())
                .recoverySuggestions(recoverySuggestions)
                .estimatedRecoveryDays(recoveryDays)
                .build();
    }

    public void applyOverloadEffects(UserState state, OverloadCheckResult result) {
        if (!result.isOverloaded()) {
            return;
        }

        state.setEnergy(Math.max(0, state.getEnergy() - result.getEnergyDrop()));
        state.setIsOverloaded(true);
    }

    private double calculateEnergyDrop(String overloadLevel) {
        return switch (overloadLevel) {
            case "mild" -> 10;
            case "moderate" -> 20;
            case "severe" -> ENERGY_DROP_OVERLOAD;
            default -> 0;
        };
    }

    private double calculateGrowthMultiplier(String overloadLevel) {
        return switch (overloadLevel) {
            case "mild" -> 0.7;
            case "moderate" -> 0.4;
            case "severe" -> GROWTH_MULTIPLIER_OVERLOAD;
            default -> 1.0;
        };
    }

    private double calculateHappinessDrop(String overloadLevel) {
        return switch (overloadLevel) {
            case "mild" -> 5;
            case "moderate" -> 10;
            case "severe" -> HAPPINESS_DROP_OVERLOAD;
            default -> 0;
        };
    }

    private List<String> generateRecoverySuggestions(OverloadCheckResult result) {
        List<String> suggestions = new ArrayList<>();

        if ("severe".equals(result.getOverloadLevel())) {
            suggestions.add("建议立即停止所有高强度活动，进行全面休息");
            suggestions.add("考虑安排1-2天的完全休息时间");
            suggestions.add("优先进行睡眠和放松活动，避免任何形式的压力");
        } else if ("moderate".equals(result.getOverloadLevel())) {
            suggestions.add("减少工作和学习强度，降低注意力消耗");
            suggestions.add("增加休息和娱乐时间，恢复精力");
            suggestions.add("避免连续高强度工作，采用番茄工作法");
        } else {
            suggestions.add("注意劳逸结合，适当增加休息时间");
            suggestions.add("减少低价值活动，提高时间利用效率");
        }

        suggestions.add("建议监测精力和倦怠值的变化趋势");
        suggestions.add("合理分配注意力，避免短期过度消耗");

        return suggestions;
    }

    private int estimateRecoveryDays(String overloadLevel) {
        return switch (overloadLevel) {
            case "mild" -> 1;
            case "moderate" -> 2;
            case "severe" -> 4;
            default -> 0;
        };
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class OverloadCheckResult {
        private boolean isOverloaded;
        private String overloadLevel;
        private List<String> overloadReasons;
        private double energyDrop;
        private double growthMultiplier;
        private double happinessDrop;
    }
}
