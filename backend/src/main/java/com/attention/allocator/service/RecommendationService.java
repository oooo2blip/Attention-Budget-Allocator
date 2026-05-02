package com.attention.allocator.service;

import com.attention.allocator.dto.RecommendationDTO;
import com.attention.allocator.entity.DailyResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final TrendAnalysisService trendAnalysisService;

    private static final int ANALYSIS_DAYS = 7;

    private static final double ENTERTAINMENT_WASTE_THRESHOLD = 30.0;
    private static final double HIGH_ENTERTAINMENT_WASTE_THRESHOLD = 50.0;
    private static final double LOW_GROWTH_THRESHOLD = 30.0;
    private static final double VERY_LOW_GROWTH_THRESHOLD = 20.0;
    private static final double LOW_HAPPINESS_THRESHOLD = 30.0;

    public List<RecommendationDTO> generateRecommendations() {
        List<RecommendationDTO> recommendations = new ArrayList<>();
        
        TrendAnalysisService.TrendAnalysisResult trends = 
                trendAnalysisService.analyzeTrends(ANALYSIS_DAYS);
        
        if (!trends.isHasData()) {
            recommendations.add(RecommendationDTO.builder()
                    .category("数据不足")
                    .title("缺少历史数据")
                    .description("系统尚未收集到足够的历史数据来生成个性化建议。")
                    .severity("info")
                    .suggestions(List.of(
                            "开始记录您的注意力分配",
                            "至少连续记录7天以获得更准确的建议",
                            "每天完成分配后点击保存"
                    ))
                    .icon("📊")
                    .build());
            return recommendations;
        }

        checkEntertainmentWaste(trends, recommendations);
        checkLowGrowth(trends, recommendations);
        checkLowHappiness(trends, recommendations);
        checkTrendDirections(trends, recommendations);
        checkBalance(trends, recommendations);

        if (recommendations.isEmpty()) {
            recommendations.add(RecommendationDTO.builder()
                    .category("状态良好")
                    .title("注意力分配状态良好")
                    .description("您最近的注意力分配模式较为平衡，继续保持！")
                    .severity("success")
                    .suggestions(List.of(
                            "继续保持当前的平衡分配",
                            "定期查看趋势分析了解长期变化",
                            "根据实际情况适时调整注意力分配"
                    ))
                    .currentValue(trends.getAvgGrowth())
                    .threshold(LOW_GROWTH_THRESHOLD)
                    .icon("✅")
                    .build());
        }

        return recommendations;
    }

    private void checkEntertainmentWaste(TrendAnalysisService.TrendAnalysisResult trends,
                                          List<RecommendationDTO> recommendations) {
        double avgWaste = trends.getAvgWasteRate();
        
        if (avgWaste > HIGH_ENTERTAINMENT_WASTE_THRESHOLD) {
            recommendations.add(RecommendationDTO.builder()
                    .category("注意力浪费")
                    .title("娱乐占比过高")
                    .description(String.format("过去7天平均浪费率为%.1f%%，远高于健康水平。", avgWaste))
                    .severity("warning")
                    .suggestions(List.of(
                            "设定每天的娱乐时间上限",
                            "尝试用更有价值的活动替代部分娱乐",
                            "考虑将娱乐作为完成目标后的奖励",
                            "使用番茄工作法提高工作效率"
                    ))
                    .currentValue(avgWaste)
                    .threshold(HIGH_ENTERTAINMENT_WASTE_THRESHOLD)
                    .icon("⚠️")
                    .build());
        } else if (avgWaste > ENTERTAINMENT_WASTE_THRESHOLD) {
            recommendations.add(RecommendationDTO.builder()
                    .category("注意力浪费")
                    .title("娱乐占比偏高")
                    .description(String.format("过去7天平均浪费率为%.1f%%，建议适当减少低价值活动。", avgWaste))
                    .severity("info")
                    .suggestions(List.of(
                            "适当减少娱乐时间",
                            "增加学习和工作的时间占比",
                            "尝试发现更有意义的休闲方式"
                    ))
                    .currentValue(avgWaste)
                    .threshold(ENTERTAINMENT_WASTE_THRESHOLD)
                    .icon("💡")
                    .build());
        }
    }

    private void checkLowGrowth(TrendAnalysisService.TrendAnalysisResult trends,
                                 List<RecommendationDTO> recommendations) {
        double avgGrowth = trends.getAvgGrowth();
        
        if (avgGrowth < VERY_LOW_GROWTH_THRESHOLD) {
            recommendations.add(RecommendationDTO.builder()
                    .category("成长不足")
                    .title("长期成长严重不足")
                    .description(String.format("过去7天平均成长值仅为%.1f，这会影响长期发展。", avgGrowth))
                    .severity("warning")
                    .suggestions(List.of(
                            "增加学习类任务的时间分配",
                            "优先完成高权重的工作任务",
                            "设定明确的长期目标并分解执行",
                            "每天至少安排1-2小时专注学习时间"
                    ))
                    .currentValue(avgGrowth)
                    .threshold(VERY_LOW_GROWTH_THRESHOLD)
                    .icon("🚨")
                    .build());
        } else if (avgGrowth < LOW_GROWTH_THRESHOLD) {
            recommendations.add(RecommendationDTO.builder()
                    .category("成长不足")
                    .title("长期收益偏低")
                    .description(String.format("过去7天平均成长值为%.1f，建议增加学习和工作投入。", avgGrowth))
                    .severity("info")
                    .suggestions(List.of(
                            "每天安排固定的学习时间",
                            "选择权重更高的任务优先完成",
                            "考虑提升现有任务的重要性权重"
                    ))
                    .currentValue(avgGrowth)
                    .threshold(LOW_GROWTH_THRESHOLD)
                    .icon("📈")
                    .build());
        }
    }

    private void checkLowHappiness(TrendAnalysisService.TrendAnalysisResult trends,
                                    List<RecommendationDTO> recommendations) {
        double avgHappiness = trends.getAvgHappiness();
        
        if (avgHappiness < LOW_HAPPINESS_THRESHOLD) {
            recommendations.add(RecommendationDTO.builder()
                    .category("快乐不足")
                    .title("即时快乐偏低")
                    .description(String.format("过去7天平均快乐值为%.1f，生活可能过于压抑。", avgHappiness))
                    .severity("info")
                    .suggestions(List.of(
                            "适当安排一些娱乐或社交活动",
                            "学会在工作中找到乐趣",
                            "保证充足的休息和放松时间",
                            "培养健康的兴趣爱好"
                    ))
                    .currentValue(avgHappiness)
                    .threshold(LOW_HAPPINESS_THRESHOLD)
                    .icon("😊")
                    .build());
        }
    }

    private void checkTrendDirections(TrendAnalysisService.TrendAnalysisResult trends,
                                       List<RecommendationDTO> recommendations) {
        if (trends.getGrowthTrend() == TrendAnalysisService.TrendDirection.DOWN) {
            recommendations.add(RecommendationDTO.builder()
                    .category("趋势预警")
                    .title("成长值呈下降趋势")
                    .description("近期成长值持续下降，请关注是否过度沉迷短期快乐。")
                    .severity("warning")
                    .suggestions(List.of(
                            "回顾最近的任务分配变化",
                            "重新确认长期目标的优先级",
                            "逐步增加学习和工作的时间占比"
                    ))
                    .icon("📉")
                    .build());
        }

        if (trends.getWasteTrend() == TrendAnalysisService.TrendDirection.UP) {
            recommendations.add(RecommendationDTO.builder()
                    .category("趋势预警")
                    .title("浪费率呈上升趋势")
                    .description("近期注意力浪费率持续上升，低价值活动逐渐增多。")
                    .severity("warning")
                    .suggestions(List.of(
                            "识别并减少无意义的娱乐活动",
                            "设置每日娱乐时间提醒",
                            "用更有价值的活动替代低价值行为"
                    ))
                    .icon("⚠️")
                    .build());
        }
    }

    private void checkBalance(TrendAnalysisService.TrendAnalysisResult trends,
                               List<RecommendationDTO> recommendations) {
        double avgHappiness = trends.getAvgHappiness();
        double avgGrowth = trends.getAvgGrowth();
        
        double happinessGrowthRatio = avgGrowth > 0 ? avgHappiness / avgGrowth : 0;
        
        if (happinessGrowthRatio > 3.0) {
            recommendations.add(RecommendationDTO.builder()
                    .category("平衡建议")
                    .title("快乐与成长失衡")
                    .description("当前分配过于偏向短期快乐，长期成长投入不足。")
                    .severity("info")
                    .suggestions(List.of(
                            "寻求即时快乐和长期收益的平衡",
                            "尝试延迟满足，建立更强的自制力",
                            "将学习和工作与快乐体验相结合"
                    ))
                    .icon("⚖️")
                    .build());
        }
    }
}
