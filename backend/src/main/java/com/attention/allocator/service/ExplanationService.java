package com.attention.allocator.service;

import com.attention.allocator.dto.ExplanationDTO;
import com.attention.allocator.entity.Persona;
import com.attention.allocator.entity.DailyEnvironment;
import com.attention.allocator.entity.UserState;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.enums.RewardType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExplanationService {

    public ExplanationDTO explainHappiness(double baseHappiness, double finalHappiness,
                                             Persona persona, DailyEnvironment env, UserState state,
                                             TaskType taskType, RewardType rewardType,
                                             double entertainmentRatio, double dynamicValueFactor) {
        List<ExplanationDTO.ExplanationFactor> factors = new ArrayList<>();

        if (persona != null) {
            double happinessWeight = persona.getHappinessWeight();
            if (happinessWeight > 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "快乐偏好",
                        "即时享受型人格，对快乐体验更敏感",
                        happinessWeight - 1.0,
                        "Persona: " + persona.getName()
                ));
            } else if (happinessWeight < 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "快乐偏好",
                        "长期导向型人格，对即时快乐体验不敏感",
                        1.0 - happinessWeight,
                        "Persona: " + persona.getName()
                ));
            }

            if (persona.getStressSensitivity() > 0.6) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "压力敏感",
                        "压力敏感度较高，负面体验影响更大",
                        persona.getStressSensitivity() * 0.2,
                        "Persona: " + persona.getName()
                ));
            }
        }

        if (env != null) {
            double happinessModifier = env.getHappinessModifier();
            if (happinessModifier > 0) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "心情状态",
                        env.getMoodDescription(),
                        happinessModifier / 20.0,
                        "Environment: 当日心情"
                ));
            } else if (happinessModifier < 0) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "心情状态",
                        env.getMoodDescription(),
                        Math.abs(happinessModifier) / 20.0,
                        "Environment: 当日心情"
                ));
            }
        }

        if (state != null) {
            double energyMultiplier = state.getEnergyMultiplier();
            if (energyMultiplier < 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.STATE.name(),
                        "精力不足",
                        "精力值偏低导致体验质量下降",
                        1.0 - energyMultiplier,
                        "State: 精力=" + String.format("%.1f", state.getEnergy())
                ));
            }

            double burnoutMultiplier = state.getBurnoutMultiplier();
            if (burnoutMultiplier < 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.STATE.name(),
                        "倦怠影响",
                        "倦怠值偏高导致快乐体验衰减",
                        1.0 - burnoutMultiplier,
                        "State: 倦怠=" + String.format("%.1f", state.getBurnout())
                ));
            }
        }

        if (taskType != null) {
            switch (taskType) {
                case ENTERTAINMENT:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "娱乐类任务",
                            "娱乐类任务天生带来高快乐体验",
                            0.8,
                            "TaskType: ENTERTAINMENT"
                    ));
                    break;
                case SOCIAL:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "社交类任务",
                            "社交活动带来积极的情感体验",
                            0.3,
                            "TaskType: SOCIAL"
                    ));
                    break;
                case WORK:
                    factors.add(ExplanationDTO.ExplanationFactor.negative(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "工作类任务",
                            "工作任务通常带来较少即时快乐",
                            0.4,
                            "TaskType: WORK"
                    ));
                    break;
                case LEARNING:
                    factors.add(ExplanationDTO.ExplanationFactor.negative(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "学习类任务",
                            "学习活动即时快乐较低但长期价值高",
                            0.6,
                            "TaskType: LEARNING"
                    ));
                    break;
            }
        }

        if (rewardType != null) {
            switch (rewardType) {
                case SHORT_TERM_HAPPINESS:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.REWARD_TYPE.name(),
                            "即时奖励",
                            "即时反馈带来快速快乐体验",
                            1.0,
                            "RewardType: SHORT_TERM_HAPPINESS"
                    ));
                    break;
                case LONG_TERM_GAIN:
                    factors.add(ExplanationDTO.ExplanationFactor.negative(
                            ExplanationDTO.FactorType.REWARD_TYPE.name(),
                            "延迟奖励",
                            "长期收益带来较少即时快乐",
                            0.5,
                            "RewardType: LONG_TERM_GAIN"
                    ));
                    break;
                case NO_FEEDBACK:
                    factors.add(ExplanationDTO.ExplanationFactor.neutral(
                            ExplanationDTO.FactorType.REWARD_TYPE.name(),
                            "无反馈",
                            "缺乏明确反馈，快乐体验不明显",
                            "RewardType: NO_FEEDBACK"
                    ));
                    break;
            }
        }

        if (entertainmentRatio > 0.3) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.ALLOCATION.name(),
                    "娱乐占比过高",
                    String.format("娱乐占比(%.1f%%)超过30%%阈值，产生边际递减", entertainmentRatio * 100),
                    (entertainmentRatio - 0.3) * 2,
                    "Allocation: 娱乐占比"
            ));
        }

        if (dynamicValueFactor < 1.0) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.DYNAMIC_VALUE.name(),
                    "收益递减",
                    "重复执行相同类型任务导致体验边际递减",
                    1.0 - dynamicValueFactor,
                    "DynamicValue: 重复行为"
            ));
        } else if (dynamicValueFactor > 1.0) {
            factors.add(ExplanationDTO.ExplanationFactor.positive(
                    ExplanationDTO.FactorType.DYNAMIC_VALUE.name(),
                    "价值恢复",
                    "长时间未执行该类型任务，新鲜感恢复",
                    dynamicValueFactor - 1.0,
                    "DynamicValue: 新鲜感"
            ));
        }

        return ExplanationDTO.builder()
                .metricName(ExplanationDTO.MetricType.HAPPINESS.name())
                .metricDisplayName(ExplanationDTO.MetricType.HAPPINESS.getDisplayName())
                .icon(ExplanationDTO.MetricType.HAPPINESS.getIcon())
                .baseValue(baseHappiness)
                .finalValue(finalHappiness)
                .factors(factors)
                .summary(generateHappinessSummary(factors, baseHappiness, finalHappiness))
                .build();
    }

    public ExplanationDTO explainGrowth(double baseGrowth, double finalGrowth,
                                          Persona persona, DailyEnvironment env, UserState state,
                                          TaskType taskType, RewardType rewardType,
                                          double focusMultiplier, double dynamicValueFactor) {
        List<ExplanationDTO.ExplanationFactor> factors = new ArrayList<>();

        if (persona != null) {
            double growthWeight = persona.getGrowthWeight();
            if (growthWeight > 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "成长偏好",
                        "长期导向型人格，对成长类活动更投入",
                        growthWeight - 1.0,
                        "Persona: " + persona.getName()
                ));
            }

            if (persona.getSelfControl() > 0.6) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "自控力强",
                        "高自控力提高学习和工作效率",
                        persona.getSelfControl() * 0.3,
                        "Persona: " + persona.getName()
                ));
            }

            if (persona.getCuriosity() > 0.6) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "探索欲强",
                        "好奇心强，学习新知识更积极",
                        persona.getCuriosity() * 0.2,
                        "Persona: " + persona.getName()
                ));
            }
        }

        if (env != null) {
            double interruptionReduction = env.getFocusReductionFromInterruption();
            if (interruptionReduction > 0.1) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "环境干扰",
                        env.getInterruptionDescription(),
                        interruptionReduction,
                        "Environment: 干扰度=" + String.format("%.1f", env.getInterruption())
                ));
            }

            if (env.getSleepQuality() < 0.5) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "睡眠质量",
                        env.getSleepDescription() + "，影响学习效率",
                        (0.5 - env.getSleepQuality()) * 0.5,
                        "Environment: 睡眠质量=" + String.format("%.1f", env.getSleepQuality())
                ));
            }
        }

        if (state != null) {
            double energyMultiplier = state.getEnergyMultiplier();
            if (energyMultiplier < 1.0) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.STATE.name(),
                        "精力不足",
                        "精力值偏低导致学习效率下降",
                        1.0 - energyMultiplier,
                        "State: 精力=" + String.format("%.1f", state.getEnergy())
                ));
            }
        }

        if (taskType != null) {
            switch (taskType) {
                case LEARNING:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "学习类任务",
                            "学习活动直接带来成长",
                            1.0,
                            "TaskType: LEARNING"
                    ));
                    break;
                case WORK:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "工作类任务",
                            "工作实践带来技能提升",
                            0.5,
                            "TaskType: WORK"
                    ));
                    break;
                case ENTERTAINMENT:
                    factors.add(ExplanationDTO.ExplanationFactor.negative(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "娱乐类任务",
                            "娱乐活动几乎不带来长期成长",
                            0.7,
                            "TaskType: ENTERTAINMENT"
                    ));
                    break;
                case SOCIAL:
                    factors.add(ExplanationDTO.ExplanationFactor.neutral(
                            ExplanationDTO.FactorType.TASK_TYPE.name(),
                            "社交类任务",
                            "社交活动带来人际关系成长",
                            "TaskType: SOCIAL"
                    ));
                    break;
            }
        }

        if (rewardType != null) {
            switch (rewardType) {
                case LONG_TERM_GAIN:
                    factors.add(ExplanationDTO.ExplanationFactor.positive(
                            ExplanationDTO.FactorType.REWARD_TYPE.name(),
                            "延迟奖励",
                            "长期收益型任务具有高成长潜力",
                            1.5,
                            "RewardType: LONG_TERM_GAIN"
                    ));
                    break;
                case SHORT_TERM_HAPPINESS:
                    factors.add(ExplanationDTO.ExplanationFactor.negative(
                            ExplanationDTO.FactorType.REWARD_TYPE.name(),
                            "即时奖励",
                            "即时快乐型任务成长价值较低",
                            0.7,
                            "RewardType: SHORT_TERM_HAPPINESS"
                    ));
                    break;
            }
        }

        if (focusMultiplier > 1.0) {
            factors.add(ExplanationDTO.ExplanationFactor.positive(
                    ExplanationDTO.FactorType.STATE.name(),
                    "专注状态",
                    "专注度高，学习效率提升",
                    focusMultiplier - 1.0,
                    "State: 专注度提升"
            ));
        }

        if (dynamicValueFactor < 1.0) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.DYNAMIC_VALUE.name(),
                    "收益递减",
                    "重复执行相同类型任务导致成长边际递减",
                    1.0 - dynamicValueFactor,
                    "DynamicValue: 重复行为"
            ));
        }

        return ExplanationDTO.builder()
                .metricName(ExplanationDTO.MetricType.GROWTH.name())
                .metricDisplayName(ExplanationDTO.MetricType.GROWTH.getDisplayName())
                .icon(ExplanationDTO.MetricType.GROWTH.getIcon())
                .baseValue(baseGrowth)
                .finalValue(finalGrowth)
                .factors(factors)
                .summary(generateGrowthSummary(factors, baseGrowth, finalGrowth))
                .build();
    }

    public ExplanationDTO explainBurnout(double currentBurnout, double burnoutChange,
                                           Persona persona, DailyEnvironment env, UserState state,
                                           int entertainmentAllocation, int workAllocation,
                                           int totalAllocation) {
        List<ExplanationDTO.ExplanationFactor> factors = new ArrayList<>();

        if (persona != null) {
            double burnoutMultiplier = persona.getBurnoutMultiplier();
            if (burnoutMultiplier > 1.5) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "压力敏感",
                        "压力敏感度高，更容易产生倦怠",
                        burnoutMultiplier - 1.0,
                        "Persona: " + persona.getName()
                ));
            }

            if (persona.getSelfControl() > 0.6) {
                factors.add(ExplanationDTO.ExplanationFactor.positive(
                        ExplanationDTO.FactorType.PERSONA.name(),
                        "自控力强",
                        "高自控力帮助更好地管理倦怠恢复",
                        persona.getSelfControl() * 0.2,
                        "Persona: " + persona.getName()
                ));
            }
        }

        if (env != null) {
            if (env.getWorkload() == com.attention.allocator.enums.WorkloadLevel.HIGH) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "高工作负荷",
                        "今日工作压力高，倦怠增长加速",
                        1.0,
                        "Environment: 高工作负荷"
                ));
            }

            if (env.getSleepQuality() < 0.5) {
                factors.add(ExplanationDTO.ExplanationFactor.negative(
                        ExplanationDTO.FactorType.ENVIRONMENT.name(),
                        "睡眠质量差",
                        env.getSleepDescription() + "，倦怠恢复困难",
                        (0.5 - env.getSleepQuality()) * 1.0,
                        "Environment: 睡眠质量"
                ));
            }
        }

        if (state != null && state.getEnergy() < 40) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.STATE.name(),
                    "精力透支",
                    "精力值过低，倦怠累积加速",
                    0.3,
                    "State: 精力=" + String.format("%.1f", state.getEnergy())
            ));
        }

        if (entertainmentAllocation > 40) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.ALLOCATION.name(),
                    "过度娱乐",
                    "娱乐时间过长反而增加心理倦怠",
                    0.5,
                    "Allocation: 娱乐分配=" + entertainmentAllocation
            ));
        }

        if (workAllocation > 40) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.ALLOCATION.name(),
                    "工作过载",
                    "工作时间过长增加职业倦怠",
                    0.4,
                    "Allocation: 工作分配=" + workAllocation
            ));
        }

        if (totalAllocation > 80) {
            factors.add(ExplanationDTO.ExplanationFactor.negative(
                    ExplanationDTO.FactorType.ALLOCATION.name(),
                    "总分配过高",
                    "今日注意力使用量较大，注意休息",
                    (totalAllocation - 80.0) / 20.0,
                    "Allocation: 总分配=" + totalAllocation
            ));
        }

        return ExplanationDTO.builder()
                .metricName(ExplanationDTO.MetricType.BURNOUT.name())
                .metricDisplayName(ExplanationDTO.MetricType.BURNOUT.getDisplayName())
                .icon(ExplanationDTO.MetricType.BURNOUT.getIcon())
                .baseValue(currentBurnout)
                .finalValue(currentBurnout + burnoutChange)
                .factors(factors)
                .summary(generateBurnoutSummary(factors, currentBurnout, burnoutChange))
                .build();
    }

    private String generateHappinessSummary(List<ExplanationDTO.ExplanationFactor> factors,
                                             double baseValue, double finalValue) {
        long positive = factors.stream().filter(f -> "positive".equals(f.getImpactDirection())).count();
        long negative = factors.stream().filter(f -> "negative".equals(f.getImpactDirection())).count();

        if (finalValue > baseValue * 1.3) {
            return "快乐体验显著提升：积极因素（" + positive + "个）超过消极因素（" + negative + "个）。" +
                   "人格特质、任务类型和环境状态共同促进了快乐的产生。";
        } else if (finalValue < baseValue * 0.7) {
            return "快乐体验明显下降：消极因素（" + negative + "个）主导了本次计算。" +
                   "可能原因包括精力不足、倦怠值高、或娱乐占比过高导致边际递减。";
        } else if (positive > negative) {
            return "快乐体验温和提升：积极因素（" + positive + "个）略多于消极因素（" + negative + "个）。" +
                   "整体体验平衡偏积极。";
        } else if (negative > positive) {
            return "快乐体验有所下降：消极因素（" + negative + "个）略多于积极因素（" + positive + "个）。" +
                   "建议调整任务类型或改善环境状态。";
        }
        return "快乐体验保持平衡：积极和消极因素数量相当，整体体验中性。";
    }

    private String generateGrowthSummary(List<ExplanationDTO.ExplanationFactor> factors,
                                          double baseValue, double finalValue) {
        long positive = factors.stream().filter(f -> "positive".equals(f.getImpactDirection())).count();
        long negative = factors.stream().filter(f -> "negative".equals(f.getImpactDirection())).count();

        if (finalValue > baseValue * 1.3) {
            return "成长值显著提升：学习/工作类型任务、高专注度、以及长期导向人格共同作用。" +
                   "积极因素（" + positive + "个）远超消极因素（" + negative + "个）。";
        } else if (finalValue < baseValue * 0.7) {
            return "成长值明显下降：可能原因包括娱乐类任务占比过高、环境干扰多、或精力不足。" +
                   "消极因素（" + negative + "个）主导了本次计算。";
        } else if (positive > negative) {
            return "成长值温和提升：积极因素（" + positive + "个）帮助提升学习效率。" +
                   "人格特质中的自控力和好奇心发挥了积极作用。";
        }
        return "成长值保持平衡：当前配置在成长维度上表现中性。" +
               "增加学习类任务可能会带来更多成长。";
    }

    private String generateBurnoutSummary(List<ExplanationDTO.ExplanationFactor> factors,
                                            double currentValue, double change) {
        long negative = factors.stream().filter(f -> "negative".equals(f.getImpactDirection())).count();
        long positive = factors.stream().filter(f -> "positive".equals(f.getImpactDirection())).count();

        if (change > 5) {
            return "倦怠值显著上升（+" + String.format("%.1f", change) + "）：" +
                   "消极因素（" + negative + "个）包括高工作负荷、过度娱乐、或睡眠质量差。" +
                   "建议减少高强度任务，增加休息时间。";
        } else if (change < -2) {
            return "倦怠值有所恢复（" + String.format("%.1f", change) + "）：" +
                   "积极因素（" + positive + "个）包括良好的自控力或合理的工作分配。" +
                   "继续保持健康的作息和任务平衡。";
        }
        return "倦怠值变化平稳：当前配置在可接受范围内。" +
               "消极因素（" + negative + "个）和积极因素（" + positive + "个）相互平衡。";
    }
}
