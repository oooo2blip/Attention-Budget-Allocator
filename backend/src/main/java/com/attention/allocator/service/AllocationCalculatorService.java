package com.attention.allocator.service;

import com.attention.allocator.dto.*;
import com.attention.allocator.entity.*;
import com.attention.allocator.enums.RewardType;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.enums.WorkloadLevel;
import com.attention.allocator.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AllocationCalculatorService {

    private final TaskRepository taskRepository;
    private final DailyAllocationRepository dailyAllocationRepository;
    private final DailyResultRepository dailyResultRepository;
    private final AttentionPoolService attentionPoolService;
    private final StateService stateService;
    private final BehaviorInertiaService behaviorInertiaService;
    private final OverloadService overloadService;
    private final UserStateRepository userStateRepository;
    private final PersonaService personaService;
    private final EnvironmentService environmentService;
    private final TaskDynamicValueService dynamicValueService;
    private final ExplanationService explanationService;

    private static final double MAX_HAPPINESS = 100.0;
    private static final double MAX_GROWTH = 100.0;
    
    private static final double ENTERTAINMENT_THRESHOLD_RATIO = 0.30;
    private static final double DECAY_PER_OVER_10_PERCENT = 0.10;

    public AllocationResultDTO simulateAllocation(AllocationRequestDTO request) {
        LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();
        AttentionPool pool = attentionPoolService.getOrCreatePoolForDate(date);
        
        List<Task> tasks = taskRepository.findAll();
        Map<Long, Task> taskMap = tasks.stream()
                .collect(Collectors.toMap(Task::getId, t -> t));
        
        Persona persona = null;
        if (request.getPersonaId() != null) {
            persona = personaService.getPersonaEntityById(request.getPersonaId()).orElse(null);
        }
        
        DailyEnvironment environment = environmentService.getEnvironmentEntityByDate(date).orElse(null);
        UserStateDTO currentState = stateService.getStateByDate(date);
        UserState currentStateEntity = getCurrentStateEntity(date);
        
        Map<TaskType, DynamicValueDTO> dynamicValues = dynamicValueService.getAllTypeDynamicValues(date);
        
        int totalAllocated = request.getAllocations().stream()
                .filter(item -> item.getAllocatedAmount() != null)
                .mapToInt(AllocationItemDTO::getAllocatedAmount)
                .sum();
        
        int totalAttention = pool.getTotalAttention();
        boolean isOverdraft = totalAllocated > totalAttention;
        
        if (isOverdraft && !pool.getAllowOverdraft()) {
            AllocationResultDTO result = createBasicResult(date, totalAttention, totalAllocated, isOverdraft);
            result.getWarnings().add("注意力已超支！系统不允许透支，请减少分配。");
            return result;
        }
        
        int entertainmentAllocated = calculateEntertainmentAllocation(request, taskMap);
        double entertainmentRatio = totalAllocated > 0 ? (double) entertainmentAllocated / totalAttention : 0;
        double entertainmentDecayFactor = calculateEntertainmentDecay(entertainmentRatio);
        
        Map<TaskType, Integer> typeAllocation = calculateTypeAllocation(request, taskMap);
        
        double lowValueAllocation = 0.0;
        List<AllocationResultDTO.TaskAllocationDetail> details = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        double totalHappiness = 0.0;
        double totalGrowth = 0.0;
        double baseTotalHappiness = 0.0;
        double baseTotalGrowth = 0.0;
        
        for (AllocationItemDTO item : request.getAllocations()) {
            Task task = taskMap.get(item.getTaskId());
            if (task == null) continue;
            
            int allocated = item.getAllocatedAmount() != null ? item.getAllocatedAmount() : 0;
            if (allocated <= 0) continue;
            
            DynamicValueDTO dynamicValue = dynamicValues.get(task.getType());
            double dynamicValueFactor = dynamicValue != null ? dynamicValue.getDynamicValueFactor() : 1.0;
            
            EnhancedCalculationResult result = calculateWithEnhancedEffects(
                    task, allocated, entertainmentDecayFactor, currentState,
                    persona, environment, dynamicValueFactor
            );
            
            boolean isLowValue = isLowValueTask(task);
            
            double finalHappiness = result.adjustedHappiness;
            double finalGrowth = result.adjustedGrowth;
            
            if (isLowValue && currentState.getDisciplinePenaltyMultiplier() > 1.0) {
                finalHappiness = result.adjustedHappiness / currentState.getDisciplinePenaltyMultiplier();
            }
            
            if (isLowValue) {
                lowValueAllocation += allocated;
            }
            
            AllocationResultDTO.TaskAllocationDetail.TaskAllocationDetailBuilder detailBuilder = 
                    AllocationResultDTO.TaskAllocationDetail.builder()
                            .taskId(task.getId())
                            .taskName(task.getName())
                            .taskType(task.getType().getDisplayName())
                            .rewardType(task.getRewardType().getDisplayName())
                            .allocatedAmount(allocated)
                            .happinessContribution(finalHappiness)
                            .growthContribution(finalGrowth)
                            .isLowValue(isLowValue)
                            .dynamicValueFactor(dynamicValueFactor);
            
            if (Boolean.TRUE.equals(request.getGenerateExplanations())) {
                ExplanationDTO taskExplanation = explanationService.explainHappiness(
                        result.baseHappiness, finalHappiness,
                        persona, environment, currentStateEntity,
                        task.getType(), task.getRewardType(),
                        entertainmentRatio, dynamicValueFactor
                );
                detailBuilder.taskExplanation(taskExplanation);
            }
            
            details.add(detailBuilder.build());
            
            totalHappiness += finalHappiness;
            totalGrowth += finalGrowth;
            baseTotalHappiness += result.baseHappiness;
            baseTotalGrowth += result.baseGrowth;
        }
        
        totalHappiness = Math.min(totalHappiness, MAX_HAPPINESS);
        totalGrowth = Math.min(totalGrowth, MAX_GROWTH);
        
        double wasteRate = totalAllocated > 0 ? (lowValueAllocation / totalAllocated) * 100.0 : 0.0;
        
        addEnhancedWarnings(warnings, currentState, typeAllocation, wasteRate, 
                totalGrowth, totalAllocated, persona, environment, dynamicValues);
        
        if (entertainmentRatio > ENTERTAINMENT_THRESHOLD_RATIO) {
            warnings.add(String.format("娱乐占比过高(%.1f%%)，快乐值已产生衰减(衰减系数: %.2f)", 
                    entertainmentRatio * 100, entertainmentDecayFactor));
        }
        
        if (isOverdraft) {
            warnings.add("已使用透支额度，请注意控制注意力消耗");
        }
        
        AllocationResultDTO.AllocationResultDTOBuilder resultBuilder = AllocationResultDTO.builder()
                .date(date)
                .totalAttention(totalAttention)
                .usedAttention(totalAllocated)
                .remainingAttention(totalAttention - totalAllocated)
                .isOverdraft(isOverdraft)
                .happinessValue(totalHappiness)
                .growthValue(totalGrowth)
                .wasteRate(wasteRate)
                .taskDetails(details)
                .warnings(warnings);
        
        if (persona != null) {
            resultBuilder.usedPersonaId(persona.getId())
                    .usedPersonaName(persona.getName());
        }
        
        if (environment != null) {
            resultBuilder.environment(EnvironmentDTO.fromEntity(environment));
        }
        
        if (Boolean.TRUE.equals(request.getGenerateExplanations())) {
            int entertainmentAllocation = typeAllocation.getOrDefault(TaskType.ENTERTAINMENT, 0);
            int workAllocation = typeAllocation.getOrDefault(TaskType.WORK, 0);
            
            ExplanationDTO happinessExplanation = explanationService.explainHappiness(
                    baseTotalHappiness, totalHappiness,
                    persona, environment, currentStateEntity,
                    null, null, entertainmentRatio, 1.0
            );
            
            ExplanationDTO growthExplanation = explanationService.explainGrowth(
                    baseTotalGrowth, totalGrowth,
                    persona, environment, currentStateEntity,
                    null, null, currentState.getFocusMultiplier(), 1.0
            );
            
            UserState stateForBurnout = currentStateEntity != null ? currentStateEntity : 
                    UserState.builder().burnout(10.0).build();
            
            ExplanationDTO burnoutExplanation = explanationService.explainBurnout(
                    stateForBurnout.getBurnout(), calculateProjectedBurnoutChange(
                            typeAllocation, totalAllocated, persona, environment, stateForBurnout
                    ),
                    persona, environment, stateForBurnout,
                    entertainmentAllocation, workAllocation, totalAllocated
            );
            
            AllocationResultDTO.ResultExplanations explanations = AllocationResultDTO.ResultExplanations.builder()
                    .happinessExplanation(happinessExplanation)
                    .growthExplanation(growthExplanation)
                    .burnoutExplanation(burnoutExplanation)
                    .overallSummary(generateOverallSummary(totalHappiness, totalGrowth, wasteRate, 
                            persona, environment, dynamicValues))
                    .build();
            
            resultBuilder.explanations(explanations);
        }
        
        return resultBuilder.build();
    }

    @Transactional
    public AllocationResultDTO saveAndCalculateAllocation(AllocationRequestDTO request) {
        LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();
        
        AllocationResultDTO result = simulateAllocation(request);
        
        if (result.getIsOverdraft() && !isOverdraftAllowed(date)) {
            result.getWarnings().add(0, "无法保存：注意力超支且不允许透支");
            return result;
        }
        
        dailyAllocationRepository.deleteByDate(date);
        
        List<Task> tasks = taskRepository.findAll();
        Map<Long, Task> taskMap = tasks.stream()
                .collect(Collectors.toMap(Task::getId, t -> t));
        
        Map<TaskType, Integer> typeAllocation = calculateTypeAllocation(request, taskMap);
        
        for (AllocationItemDTO item : request.getAllocations()) {
            if (item.getAllocatedAmount() == null || item.getAllocatedAmount() <= 0) continue;
            
            taskRepository.findById(item.getTaskId()).ifPresent(task -> {
                DailyAllocation allocation = new DailyAllocation();
                allocation.setDate(date);
                allocation.setTask(task);
                allocation.setAllocatedAmount(item.getAllocatedAmount());
                dailyAllocationRepository.save(allocation);
                
                dynamicValueService.recordTaskUsage(task.getId(), task.getType(), date, item.getAllocatedAmount());
            });
        }
        
        for (Map.Entry<TaskType, Integer> entry : typeAllocation.entrySet()) {
            dynamicValueService.recordTypeUsage(entry.getKey(), date, entry.getValue());
        }
        
        behaviorInertiaService.updateInertiaFromAllocation(typeAllocation, date);
        
        UserState currentState = getCurrentStateEntity(date);
        if (currentState != null) {
            StateEffectResult effects = calculateEnhancedStateEffects(
                    result, typeAllocation, currentState, 
                    result.getUsedPersonaId() != null ? 
                            personaService.getPersonaEntityById(result.getUsedPersonaId()).orElse(null) : null,
                    environmentService.getEnvironmentEntityByDate(date).orElse(null)
            );
            
            double inertiaBoost = 0;
            Persona persona = result.getUsedPersonaId() != null ? 
                    personaService.getPersonaEntityById(result.getUsedPersonaId()).orElse(null) : null;
            if (persona != null) {
                inertiaBoost = persona.getInertiaBoost();
            }
            
            UserState updatedState = stateService.updateStateWithInertia(
                    currentState,
                    effects.energyChange,
                    effects.focusChange,
                    effects.burnoutChange,
                    effects.disciplineChange
            );
            
            stateService.saveStateHistory(
                    updatedState,
                    effects.energyChange,
                    effects.focusChange,
                    effects.burnoutChange,
                    effects.disciplineChange
            );
            
            userStateRepository.save(updatedState);
        }
        
        DailyResult dailyResult = dailyResultRepository.findByDate(date)
                .orElseGet(DailyResult::new);
        
        dailyResult.setDate(date);
        dailyResult.setTotalAttention(result.getTotalAttention());
        dailyResult.setUsedAttention(result.getUsedAttention());
        dailyResult.setIsOverdraft(result.getIsOverdraft());
        dailyResult.setHappinessValue(result.getHappinessValue());
        dailyResult.setGrowthValue(result.getGrowthValue());
        dailyResult.setWasteRate(result.getWasteRate());
        
        dailyResultRepository.save(dailyResult);
        
        return result;
    }

    private EnhancedCalculationResult calculateWithEnhancedEffects(
            Task task, int allocated, double entertainmentDecayFactor,
            UserStateDTO state, Persona persona, DailyEnvironment env,
            double dynamicValueFactor) {
        
        double baseHappiness = calculateBaseHappiness(task, allocated, entertainmentDecayFactor);
        double baseGrowth = calculateBaseGrowth(task, allocated);
        
        double adjustedHappiness = baseHappiness;
        double adjustedGrowth = baseGrowth;
        
        if (persona != null) {
            adjustedHappiness *= persona.getHappinessWeight();
            adjustedGrowth *= persona.getGrowthWeight();
        }
        
        if (env != null) {
            adjustedHappiness += env.getHappinessModifier() * (allocated / 100.0);
            
            double focusReduction = env.getFocusReductionFromInterruption();
            if (task.getType() == TaskType.LEARNING) {
                adjustedGrowth *= (1.0 - focusReduction);
            }
        }
        
        if (state != null) {
            double energyMultiplier = state.getEnergyMultiplier();
            double burnoutMultiplier = state.getBurnoutMultiplier();
            
            adjustedHappiness *= energyMultiplier * burnoutMultiplier;
            adjustedGrowth *= energyMultiplier;
            
            if (task.getType() == TaskType.LEARNING) {
                adjustedGrowth *= state.getFocusMultiplier();
            }
        }
        
        adjustedHappiness *= dynamicValueFactor;
        adjustedGrowth *= dynamicValueFactor;
        
        return new EnhancedCalculationResult(baseHappiness, baseGrowth, adjustedHappiness, adjustedGrowth);
    }

    private double calculateProjectedBurnoutChange(
            Map<TaskType, Integer> typeAllocation, int totalAllocated,
            Persona persona, DailyEnvironment env, UserState currentState) {
        
        double burnoutChange = 0.0;
        
        int entertainmentAllocation = typeAllocation.getOrDefault(TaskType.ENTERTAINMENT, 0);
        int workAllocation = typeAllocation.getOrDefault(TaskType.WORK, 0);
        
        if (totalAllocated > 80) {
            burnoutChange += (totalAllocated - 80) * 0.1;
        }
        
        if (entertainmentAllocation > 40) {
            burnoutChange += 3.0;
        }
        
        if (workAllocation > 40) {
            burnoutChange += 2.0;
        }
        
        if (persona != null) {
            burnoutChange *= persona.getBurnoutMultiplier();
        }
        
        if (env != null) {
            burnoutChange *= env.getWorkload().getBurnoutIncreaseMultiplier();
            
            if (env.getSleepQuality() < 0.5) {
                burnoutChange += 2.0;
            }
        }
        
        return burnoutChange;
    }

    private StateEffectResult calculateEnhancedStateEffects(
            AllocationResultDTO result, Map<TaskType, Integer> typeAllocation,
            UserState currentState, Persona persona, DailyEnvironment env) {
        
        double energyChange = 0;
        double focusChange = 0;
        double burnoutChange = 0;
        double disciplineChange = 0;

        int entertainmentAllocation = typeAllocation.getOrDefault(TaskType.ENTERTAINMENT, 0);
        int learningAllocation = typeAllocation.getOrDefault(TaskType.LEARNING, 0);
        int workAllocation = typeAllocation.getOrDefault(TaskType.WORK, 0);
        int totalUsed = result.getUsedAttention();

        double energyMultiplier = 1.0;
        double burnoutMultiplier = 1.0;
        
        if (env != null) {
            energyMultiplier = env.getWorkload().getEnergyConsumptionMultiplier();
            burnoutMultiplier = env.getWorkload().getBurnoutIncreaseMultiplier();
        }

        if (totalUsed > 80) {
            energyChange -= (totalUsed - 80) * 0.3 * energyMultiplier;
        }

        if (entertainmentAllocation > 40) {
            burnoutChange += 5.0 * burnoutMultiplier;
            focusChange -= 3;
        }

        if (learningAllocation > 30) {
            disciplineChange += 2.0;
            if (currentState.getDiscipline() > 50) {
                focusChange += 2;
            }
        }

        if (workAllocation > 40) {
            energyChange -= 5 * energyMultiplier;
        }

        if (result.getWasteRate() < 20) {
            disciplineChange += 1;
        }

        if (result.getWasteRate() > 50) {
            if (currentState.getDiscipline() > 40) {
                disciplineChange -= 1;
            }
        }
        
        if (persona != null) {
            burnoutChange *= persona.getBurnoutMultiplier();
            
            if (persona.getSelfControl() > 0.6) {
                disciplineChange += persona.getSelfControl() * 0.5;
            }
        }
        
        if (env != null) {
            double sleepRecovery = env.getRecoveryMultiplierFromSleep();
            if (sleepRecovery > 0.8) {
                energyChange += (sleepRecovery - 0.5) * 5;
            }
        }

        return new StateEffectResult(energyChange, focusChange, burnoutChange, disciplineChange);
    }

    private void addEnhancedWarnings(List<String> warnings,
                                        UserStateDTO state,
                                        Map<TaskType, Integer> typeAllocation,
                                        double wasteRate,
                                        double totalGrowth,
                                        int totalAllocated,
                                        Persona persona,
                                        DailyEnvironment env,
                                        Map<TaskType, DynamicValueDTO> dynamicValues) {
        
        if (state.getEnergy() < 40) {
            warnings.add(String.format("⚠️ 精力值偏低(%.1f)，所有任务收益已下降(系数: %.2f)", 
                    state.getEnergy(), state.getEnergyMultiplier()));
        }
        
        if (state.getBurnout() > 50) {
            warnings.add(String.format("⚠️ 倦怠值偏高(%.1f)，快乐值和成长值已衰减(快乐系数: %.2f)", 
                    state.getBurnout(), state.getBurnoutMultiplier()));
        }
        
        if (state.getFocus() > 80) {
            warnings.add(String.format("✨ 专注度很高(%.1f)，学习类任务收益提升(系数: %.2f)", 
                    state.getFocus(), state.getFocusMultiplier()));
        }
        
        if (state.getDiscipline() > 60 && wasteRate > 30) {
            warnings.add(String.format("💪 自律惯性较强(%.1f)，浪费行为的负面影响会被放大(惩罚系数: %.2f)", 
                    state.getDiscipline(), state.getDisciplinePenaltyMultiplier()));
        }
        
        if (wasteRate > 40) {
            warnings.add(String.format("注意力浪费率较高(%.1f%%)，建议减少低价值行为", wasteRate));
        }
        
        if (totalGrowth < 20 && totalAllocated > 0) {
            warnings.add("成长值偏低，建议增加学习和工作类任务");
        }
        
        if (persona != null) {
            if (persona.getStressSensitivity() > 0.7 && state.getBurnout() > 30) {
                warnings.add("⚠️ 您的压力敏感度较高，请注意控制倦怠值");
            }
            
            if (persona.getDelayRewardBias() < 0.3 && totalGrowth < 30) {
                warnings.add("💡 您的即时快乐偏好较强，建议适当平衡长期成长任务");
            }
        }
        
        if (env != null) {
            if (env.getWorkload() == com.attention.allocator.enums.WorkloadLevel.HIGH) {
                warnings.add("⚡ 今日工作负荷较高，注意精力管理");
            }
            
            if (env.getInterruption() > 0.6) {
                warnings.add("🚫 今日环境干扰较多，专注效率可能下降");
            }
            
            if (env.getSleepQuality() < 0.4) {
                warnings.add("😴 昨晚睡眠质量较差，精力恢复受限");
            }
        }
        
        for (Map.Entry<TaskType, DynamicValueDTO> entry : dynamicValues.entrySet()) {
            DynamicValueDTO value = entry.getValue();
            if (value.getDynamicValueFactor() < 0.6) {
                warnings.add(String.format("🔄 %s类任务已连续执行%d天，收益显著递减，建议调整", 
                        entry.getKey().getDisplayName(), value.getConsecutiveDays()));
            }
        }
    }

    private List<String> generateOverallSummary(
            double totalHappiness, double totalGrowth, double wasteRate,
            Persona persona, DailyEnvironment env,
            Map<TaskType, DynamicValueDTO> dynamicValues) {
        
        List<String> summary = new ArrayList<>();
        
        if (totalHappiness > 70 && totalGrowth > 50) {
            summary.add("✨ 本次分配平衡优秀：快乐值和成长值均表现良好");
        } else if (totalHappiness > 70) {
            summary.add("😊 快乐值表现优秀，但成长值尚有提升空间");
        } else if (totalGrowth > 50) {
            summary.add("📈 成长值表现良好，但快乐值可能偏低");
        } else {
            summary.add("⚠️ 本次分配表现一般，建议调整任务组合");
        }
        
        if (wasteRate < 20) {
            summary.add("💪 注意力使用效率很高，低价值行为占比低");
        } else if (wasteRate > 50) {
            summary.add("⚠️ 注意力浪费率较高，建议减少低价值活动");
        }
        
        if (persona != null) {
            if (persona.getDelayRewardBias() > 0.6 && totalGrowth > 40) {
                summary.add("🎯 您的长期导向人格特质与当前分配策略匹配良好");
            }
        }
        
        if (env != null && env.getWorkload() == WorkloadLevel.HIGH) {
            summary.add("📋 今日工作压力较大，建议适当增加休息时间");
        }
        
        return summary;
    }

    private boolean isLowValueTask(Task task) {
        boolean baseLowValue = false;
        
        if (task.getType() == TaskType.ENTERTAINMENT) {
            baseLowValue = true;
        }
        
        if (task.getRewardType() == RewardType.NO_FEEDBACK && task.getWeight() < 1.0) {
            baseLowValue = true;
        }
        
        if (task.getWeight() < 0.6) {
            baseLowValue = true;
        }
        
        return baseLowValue;
    }

    private Map<TaskType, Integer> calculateTypeAllocation(AllocationRequestDTO request,
                                                              Map<Long, Task> taskMap) {
        Map<TaskType, Integer> typeAllocation = new EnumMap<>(TaskType.class);
        
        for (AllocationItemDTO item : request.getAllocations()) {
            Task task = taskMap.get(item.getTaskId());
            if (task != null && item.getAllocatedAmount() != null) {
                typeAllocation.merge(task.getType(), item.getAllocatedAmount(), Integer::sum);
            }
        }
        
        return typeAllocation;
    }

    private UserState getCurrentStateEntity(LocalDate date) {
        return userStateRepository.findByDate(date)
                .or(() -> userStateRepository.findPreviousState(date))
                .orElse(null);
    }

    private boolean isOverdraftAllowed(LocalDate date) {
        AttentionPool pool = attentionPoolService.getPoolByDate(date);
        return pool != null && pool.getAllowOverdraft();
    }

    private int calculateEntertainmentAllocation(AllocationRequestDTO request, Map<Long, Task> taskMap) {
        return request.getAllocations().stream()
                .filter(item -> {
                    Task task = taskMap.get(item.getTaskId());
                    return task != null && task.getType() == TaskType.ENTERTAINMENT;
                })
                .mapToInt(item -> item.getAllocatedAmount() != null ? item.getAllocatedAmount() : 0)
                .sum();
    }

    private double calculateEntertainmentDecay(double entertainmentRatio) {
        if (entertainmentRatio <= ENTERTAINMENT_THRESHOLD_RATIO) {
            return 1.0;
        }
        
        double overRatio = entertainmentRatio - ENTERTAINMENT_THRESHOLD_RATIO;
        int overTenths = (int) Math.ceil(overRatio / 0.10);
        
        double decay = 1.0 - (overTenths * DECAY_PER_OVER_10_PERCENT);
        return Math.max(decay, 0.3);
    }

    private double calculateBaseHappiness(Task task, int allocated, double entertainmentDecayFactor) {
        double baseHappiness = 0;
        double rewardMultiplier = 1.0;
        double typeMultiplier = 1.0;
        
        switch (task.getRewardType()) {
            case SHORT_TERM_HAPPINESS:
                rewardMultiplier = 2.0;
                break;
            case LONG_TERM_GAIN:
                rewardMultiplier = 0.5;
                break;
            case NO_FEEDBACK:
                rewardMultiplier = 0.8;
                break;
        }
        
        switch (task.getType()) {
            case ENTERTAINMENT:
                typeMultiplier = 1.8;
                break;
            case SOCIAL:
                typeMultiplier = 1.3;
                break;
            case WORK:
                typeMultiplier = 0.6;
                break;
            case LEARNING:
                typeMultiplier = 0.4;
                break;
        }
        
        baseHappiness = allocated * rewardMultiplier * typeMultiplier;
        
        if (task.getType() == TaskType.ENTERTAINMENT) {
            baseHappiness *= entertainmentDecayFactor;
        }
        
        return baseHappiness;
    }

    private double calculateBaseGrowth(Task task, int allocated) {
        double baseGrowth = 0;
        double rewardMultiplier = 1.0;
        double typeMultiplier = 1.0;
        
        switch (task.getRewardType()) {
            case LONG_TERM_GAIN:
                rewardMultiplier = 2.5;
                break;
            case SHORT_TERM_HAPPINESS:
                rewardMultiplier = 0.3;
                break;
            case NO_FEEDBACK:
                rewardMultiplier = 0.5;
                break;
        }
        
        switch (task.getType()) {
            case LEARNING:
                typeMultiplier = 2.0;
                break;
            case WORK:
                typeMultiplier = 1.5;
                break;
            case SOCIAL:
                typeMultiplier = 0.8;
                break;
            case ENTERTAINMENT:
                typeMultiplier = 0.3;
                break;
        }
        
        double weightBonus = task.getWeight() != null ? task.getWeight() : 1.0;
        
        baseGrowth = allocated * rewardMultiplier * typeMultiplier * weightBonus;
        
        return baseGrowth;
    }

    private AllocationResultDTO createBasicResult(LocalDate date, int totalAttention, 
                                                    int usedAttention, boolean isOverdraft) {
        return AllocationResultDTO.builder()
                .date(date)
                .totalAttention(totalAttention)
                .usedAttention(usedAttention)
                .remainingAttention(totalAttention - usedAttention)
                .isOverdraft(isOverdraft)
                .happinessValue(0.0)
                .growthValue(0.0)
                .wasteRate(0.0)
                .taskDetails(new ArrayList<>())
                .warnings(new ArrayList<>())
                .build();
    }

    private record EnhancedCalculationResult(
            double baseHappiness, double baseGrowth,
            double adjustedHappiness, double adjustedGrowth) {}

    private record StateEffectResult(double energyChange, double focusChange, 
                                       double burnoutChange, double disciplineChange) {}
}
