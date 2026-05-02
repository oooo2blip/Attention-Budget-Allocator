package com.attention.allocator.service;

import com.attention.allocator.entity.DailyResult;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrendAnalysisService {

    private final HistoryService historyService;

    public TrendAnalysisResult analyzeTrends(int days) {
        List<DailyResult> results = historyService.getRecentHistory(days);
        
        if (results.isEmpty()) {
            return TrendAnalysisResult.builder()
                    .periodDays(days)
                    .hasData(false)
                    .build();
        }
        
        List<TrendDataPoint> dataPoints = results.stream()
                .map(this::convertToDataPoint)
                .collect(Collectors.toList());
        
        double avgHappiness = calculateAverage(results, DailyResult::getHappinessValue);
        double avgGrowth = calculateAverage(results, DailyResult::getGrowthValue);
        double avgWasteRate = calculateAverage(results, DailyResult::getWasteRate);
        
        TrendDirection happinessTrend = calculateTrendDirection(results, DailyResult::getHappinessValue);
        TrendDirection growthTrend = calculateTrendDirection(results, DailyResult::getGrowthValue);
        TrendDirection wasteTrend = calculateTrendDirection(results, DailyResult::getWasteRate);
        
        return TrendAnalysisResult.builder()
                .periodDays(days)
                .hasData(true)
                .dataPoints(dataPoints)
                .avgHappiness(avgHappiness)
                .avgGrowth(avgGrowth)
                .avgWasteRate(avgWasteRate)
                .happinessTrend(happinessTrend)
                .growthTrend(growthTrend)
                .wasteTrend(wasteTrend)
                .maxHappiness(findMax(results, DailyResult::getHappinessValue))
                .maxGrowth(findMax(results, DailyResult::getGrowthValue))
                .minWasteRate(findMin(results, DailyResult::getWasteRate))
                .build();
    }

    private TrendDataPoint convertToDataPoint(DailyResult result) {
        return TrendDataPoint.builder()
                .date(result.getDate())
                .happinessValue(result.getHappinessValue())
                .growthValue(result.getGrowthValue())
                .wasteRate(result.getWasteRate())
                .usedAttention(result.getUsedAttention())
                .totalAttention(result.getTotalAttention())
                .isOverdraft(result.getIsOverdraft())
                .build();
    }

    private double calculateAverage(List<DailyResult> results, 
                                    java.util.function.ToDoubleFunction<DailyResult> mapper) {
        if (results.isEmpty()) return 0.0;
        return results.stream().mapToDouble(mapper).average().orElse(0.0);
    }

    private double findMax(List<DailyResult> results, 
                           java.util.function.ToDoubleFunction<DailyResult> mapper) {
        if (results.isEmpty()) return 0.0;
        return results.stream().mapToDouble(mapper).max().orElse(0.0);
    }

    private double findMin(List<DailyResult> results, 
                           java.util.function.ToDoubleFunction<DailyResult> mapper) {
        if (results.isEmpty()) return 0.0;
        return results.stream().mapToDouble(mapper).min().orElse(0.0);
    }

    private TrendDirection calculateTrendDirection(List<DailyResult> results,
                                                    java.util.function.ToDoubleFunction<DailyResult> mapper) {
        if (results.size() < 3) {
            return TrendDirection.STABLE;
        }
        
        List<Double> values = results.stream()
                .mapToDouble(mapper)
                .boxed()
                .collect(Collectors.toList());
        
        int mid = values.size() / 2;
        double firstHalfAvg = values.subList(0, mid).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        
        double secondHalfAvg = values.subList(mid, values.size()).stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
        
        double diffPercent = firstHalfAvg > 0 
                ? (secondHalfAvg - firstHalfAvg) / firstHalfAvg * 100 
                : 0;
        
        if (diffPercent > 5) {
            return TrendDirection.UP;
        } else if (diffPercent < -5) {
            return TrendDirection.DOWN;
        } else {
            return TrendDirection.STABLE;
        }
    }

    public enum TrendDirection {
        UP("上升"),
        DOWN("下降"),
        STABLE("稳定");

        private final String displayName;

        TrendDirection(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendAnalysisResult {
        private int periodDays;
        private boolean hasData;
        private List<TrendDataPoint> dataPoints;
        private double avgHappiness;
        private double avgGrowth;
        private double avgWasteRate;
        private TrendDirection happinessTrend;
        private TrendDirection growthTrend;
        private TrendDirection wasteTrend;
        private double maxHappiness;
        private double maxGrowth;
        private double minWasteRate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TrendDataPoint {
        private LocalDate date;
        private double happinessValue;
        private double growthValue;
        private double wasteRate;
        private int usedAttention;
        private int totalAttention;
        private boolean isOverdraft;
    }
}
