package com.attention.allocator.service;

import com.attention.allocator.dto.AdvancedRecommendationDTO;
import com.attention.allocator.dto.StateTrendDTO;
import com.attention.allocator.dto.UserStateDTO;
import com.attention.allocator.entity.DailyResult;
import com.attention.allocator.repository.DailyResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdvancedRecommendationService {

    private final StateService stateService;
    private final BehaviorInertiaService behaviorInertiaService;
    private final TrendAnalysisService trendAnalysisService;
    private final DailyResultRepository dailyResultRepository;

    private static final int SHORT_TERM_DAYS = 3;
    private static final int LONG_TERM_DAYS = 14;
    private static final double BURNOUT_RISING_THRESHOLD = 40;
    private static final double GROWTH_LOW_THRESHOLD = 30;
    private static final double ENERGY_LOW_THRESHOLD = 40;

    public AdvancedRecommendationDTO.RecommendationsGroup generateAdvancedRecommendations() {
        List<AdvancedRecommendationDTO> shortTerm = new ArrayList<>();
        List<AdvancedRecommendationDTO> longTerm = new ArrayList<>();

        UserStateDTO currentState = stateService.getCurrentState();
        StateTrendDTO.StateTrendAnalysis shortTermTrend = stateService.analyzeStateTrends(SHORT_TERM_DAYS);
        StateTrendDTO.StateTrendAnalysis longTermTrend = stateService.analyzeStateTrends(LONG_TERM_DAYS);
        
        TrendAnalysisService.TrendAnalysisResult baseTrends = 
                trendAnalysisService.analyzeTrends(LONG_TERM_DAYS);

        checkShortTermStateIssues(shortTerm, currentState, shortTermTrend);
        
        checkShortTermAllocationIssues(shortTerm);
        
        checkLongTermTrendIssues(longTerm, longTermTrend, baseTrends);
        
        checkLongTermBalanceIssues(longTerm, baseTrends);
        
        checkBehaviorInertiaSuggestions(shortTerm, longTerm);

        if (shortTerm.isEmpty() && longTerm.isEmpty()) {
            shortTerm.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("状态良好")
                    .title("当前状态良好")
                    .description("您近期的注意力分配较为平衡，继续保持！")
                    .severity("success")
                    .suggestions(List.of(
                            "继续保持当前的良好习惯",
                            "定期查看趋势分析了解变化",
                            "根据实际情况适时调整分配策略"
                    ))
                    .icon("✅")
                    .build());
        }

        int urgentCount = countBySeverity(shortTerm, "warning") + countBySeverity(longTerm, "warning");
        int warningCount = countBySeverity(shortTerm, "info") + countBySeverity(longTerm, "info");
        int infoCount = countBySeverity(shortTerm, "success") + countBySeverity(longTerm, "success");

        String summary = generateSummary(shortTerm, longTerm, currentState);

        return AdvancedRecommendationDTO.RecommendationsGroup.builder()
                .shortTermRecommendations(shortTerm)
                .longTermRecommendations(longTerm)
                .summary(summary)
                .urgentCount(urgentCount)
                .warningCount(warningCount)
                .infoCount(infoCount)
                .build();
    }

    private void checkShortTermStateIssues(List<AdvancedRecommendationDTO> recommendations,
                                             UserStateDTO state,
                                             StateTrendDTO.StateTrendAnalysis trend) {
        if (state.getEnergy() < ENERGY_LOW_THRESHOLD) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("精力不足")
                    .title("精力值偏低")
                    .description(String.format("当前精力值为%.1f，已低于警戒线。", state.getEnergy()))
                    .severity("warning")
                    .suggestions(List.of(
                            "立即安排充足的休息和睡眠",
                            "减少高强度工作和学习任务",
                            "考虑进行轻度运动或户外活动",
                            "避免熬夜，保持规律作息"
                    ))
                    .icon("🔋")
                    .currentValue(state.getEnergy())
                    .threshold(ENERGY_LOW_THRESHOLD)
                    .build());
        }

        if (state.getBurnout() > BURNOUT_RISING_THRESHOLD) {
            String severity = state.getBurnout() > 60 ? "warning" : "info";
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("倦怠预警")
                    .title("倦怠值上升明显")
                    .description(String.format("当前倦怠值为%.1f，需注意劳逸结合。", state.getBurnout()))
                    .severity(severity)
                    .suggestions(List.of(
                            "增加娱乐和社交活动的时间",
                            "采用番茄工作法，每25分钟休息5分钟",
                            "安排专门的放松时间",
                            "考虑减少工作强度"
                    ))
                    .icon("😰")
                    .currentValue(state.getBurnout())
                    .threshold(BURNOUT_RISING_THRESHOLD)
                    .build());
        }

        if ("up".equals(trend.getBurnoutTrend()) && trend.getAvgBurnout() > 40) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("趋势预警")
                    .title("倦怠值呈上升趋势")
                    .description("近3天倦怠值持续上升，若不调整可能导致过度疲劳。")
                    .severity("warning")
                    .suggestions(List.of(
                            "立即调整工作和休息的平衡",
                            "增加娱乐和休闲时间",
                            "考虑减少未来2-3天的工作强度",
                            "监测精力和倦怠值的变化"
                    ))
                    .icon("📈")
                    .build());
        }
    }

    private void checkShortTermAllocationIssues(List<AdvancedRecommendationDTO> recommendations) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(SHORT_TERM_DAYS - 1);
        List<DailyResult> recentResults = dailyResultRepository.findByDateBetweenOrderByDateAsc(startDate, today);

        if (recentResults.isEmpty()) return;

        double avgWaste = recentResults.stream()
                .mapToDouble(DailyResult::getWasteRate)
                .average()
                .orElse(0);

        double avgGrowth = recentResults.stream()
                .mapToDouble(DailyResult::getGrowthValue)
                .average()
                .orElse(0);

        if (avgWaste > 40) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("注意力浪费")
                    .title("近期浪费率偏高")
                    .description(String.format("近3天平均浪费率为%.1f%%，建议减少低价值活动。", avgWaste))
                    .severity("info")
                    .suggestions(List.of(
                            "设置每日娱乐时间上限",
                            "用更有价值的活动替代部分娱乐",
                            "将娱乐作为完成目标后的奖励",
                            "使用时间管理工具监控注意力使用"
                    ))
                    .icon("💡")
                    .currentValue(avgWaste)
                    .threshold(40.0)
                    .build());
        }

        if (avgGrowth < GROWTH_LOW_THRESHOLD && !recentResults.isEmpty()) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("成长不足")
                    .title("近期成长值偏低")
                    .description(String.format("近3天平均成长值为%.1f，建议增加学习和工作投入。", avgGrowth))
                    .severity("info")
                    .suggestions(List.of(
                            "每天安排固定的学习时间",
                            "优先完成高权重的工作任务",
                            "设定明确的短期目标",
                            "考虑提升现有任务的重要性权重"
                    ))
                    .icon("📚")
                    .currentValue(avgGrowth)
                    .threshold(GROWTH_LOW_THRESHOLD)
                    .build());
        }
    }

    private void checkLongTermTrendIssues(List<AdvancedRecommendationDTO> recommendations,
                                            StateTrendDTO.StateTrendAnalysis stateTrend,
                                            TrendAnalysisService.TrendAnalysisResult baseTrends) {
        if ("down".equals(stateTrend.getDisciplineTrend()) && stateTrend.getAvgDiscipline() < 30) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("自律下降")
                    .title("自律惯性呈下降趋势")
                    .description("近两周自律值持续下降，可能影响长期目标达成。")
                    .severity("warning")
                    .suggestions(List.of(
                            "建立固定的作息规律",
                            "每天坚持完成至少一项重要任务",
                            "使用打卡或追踪工具记录进度",
                            "设定小目标并逐步实现"
                    ))
                    .icon("💪")
                    .build());
        }

        if ("down".equals(baseTrends.getGrowthTrend())) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("成长趋势")
                    .title("长期成长呈下降趋势")
                    .description("近两周成长值持续下降，长期发展可能受到影响。")
                    .severity("warning")
                    .suggestions(List.of(
                            "重新评估长期目标和优先级",
                            "增加学习和工作的时间占比",
                            "选择权重更高的任务优先完成",
                            "考虑制定详细的学习计划"
                    ))
                    .icon("📉")
                    .build());
        }

        if ("up".equals(baseTrends.getWasteTrend())) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("浪费趋势")
                    .title("注意力浪费呈上升趋势")
                    .description("近两周浪费率持续上升，低价值活动逐渐增多。")
                    .severity("info")
                    .suggestions(List.of(
                            "识别并减少无意义的娱乐活动",
                            "设置每日娱乐时间提醒",
                            "用更有价值的活动替代低价值行为",
                            "考虑使用专注模式减少干扰"
                    ))
                    .icon("⚠️")
                    .build());
        }
    }

    private void checkLongTermBalanceIssues(List<AdvancedRecommendationDTO> recommendations,
                                              TrendAnalysisService.TrendAnalysisResult trends) {
        if (!trends.isHasData()) return;

        double avgHappiness = trends.getAvgHappiness();
        double avgGrowth = trends.getAvgGrowth();

        if (avgGrowth < 25 && avgHappiness > 50) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("平衡建议")
                    .title("快乐与成长严重失衡")
                    .description("当前分配过于偏向短期快乐，长期成长投入严重不足。")
                    .severity("warning")
                    .suggestions(List.of(
                            "重新思考人生目标和优先级",
                            "每天安排至少1小时的学习时间",
                            "尝试延迟满足，建立更强的自制力",
                            "将学习和工作与快乐体验相结合"
                    ))
                    .icon("⚖️")
                    .build());
        } else if (avgHappiness < 30 && avgGrowth > 50) {
            recommendations.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("平衡建议")
                    .title("生活过于压抑")
                    .description("当前过于偏向长期成长，缺乏必要的快乐和放松。")
                    .severity("info")
                    .suggestions(List.of(
                            "适当安排娱乐和社交活动",
                            "学会在工作中找到乐趣",
                            "保证充足的休息和放松时间",
                            "培养健康的兴趣爱好"
                    ))
                    .icon("😊")
                    .build());
        }
    }

    private void checkBehaviorInertiaSuggestions(List<AdvancedRecommendationDTO> shortTerm,
                                                   List<AdvancedRecommendationDTO> longTerm) {
        var inertiaAnalysis = behaviorInertiaService.getInertiaAnalysis();
        
        String dominant = inertiaAnalysis.getDominantBehavior();
        double weight = inertiaAnalysis.getDominantBehaviorWeight();

        if ("娱乐".equals(dominant) && weight > 0.6) {
            shortTerm.add(AdvancedRecommendationDTO.builder()
                    .type("short_term")
                    .category("行为惯性")
                    .title("娱乐惯性较强")
                    .description(String.format("您近期娱乐行为的惯性权重为%.2f，较难改变。", weight))
                    .severity("info")
                    .suggestions(List.of(
                            "从小幅度改变开始，逐步减少娱乐时间",
                            "用其他有意义的活动替代部分娱乐",
                            "设置娱乐时间的硬限制",
                            "考虑将娱乐作为完成任务的奖励"
                    ))
                    .icon("🎮")
                    .currentValue(weight)
                    .threshold(0.6)
                    .build());
        }

        if ("学习".equals(dominant) && weight > 0.5) {
            longTerm.add(AdvancedRecommendationDTO.builder()
                    .type("long_term")
                    .category("行为惯性")
                    .title("学习惯性良好")
                    .description(String.format("您的学习行为惯性权重为%.2f，继续保持！", weight))
                    .severity("success")
                    .suggestions(List.of(
                            "继续保持当前的学习习惯",
                            "可以尝试挑战更有难度的学习内容",
                            "将学习成果应用到实际中",
                            "分享学习经验，巩固知识"
                    ))
                    .icon("📖")
                    .currentValue(weight)
                    .threshold(0.5)
                    .build());
        }
    }

    private int countBySeverity(List<AdvancedRecommendationDTO> recommendations, String severity) {
        return (int) recommendations.stream()
                .filter(r -> severity.equals(r.getSeverity()))
                .count();
    }

    private String generateSummary(List<AdvancedRecommendationDTO> shortTerm,
                                    List<AdvancedRecommendationDTO> longTerm,
                                    UserStateDTO state) {
        StringBuilder summary = new StringBuilder();
        
        summary.append("【状态概览】精力：").append(String.format("%.1f", state.getEnergy()))
               .append("，专注：").append(String.format("%.1f", state.getFocus()))
               .append("，倦怠：").append(String.format("%.1f", state.getBurnout()))
               .append("，自律：").append(String.format("%.1f", state.getDiscipline()))
               .append("。");
        
        if (!shortTerm.isEmpty()) {
            summary.append(" 短期建议：")
                   .append(shortTerm.size())
                   .append("条。");
        }
        
        if (!longTerm.isEmpty()) {
            summary.append(" 长期建议：")
                   .append(longTerm.size())
                   .append("条。");
        }
        
        return summary.toString();
    }
}
