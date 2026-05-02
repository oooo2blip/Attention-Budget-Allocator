package com.attention.allocator.service;

import com.attention.allocator.dto.*;
import com.attention.allocator.entity.*;
import com.attention.allocator.enums.RewardType;
import com.attention.allocator.enums.TaskType;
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
        
        UserStateDTO currentState = stateService.getStateByDate(date);
        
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
        
        for (AllocationItemDTO item : request.getAllocations()) {
            Task task = taskMap.get(item.getTaskId());
            if (task == null) continue;
            
            int allocated = item.getAllocatedAmount() != null ? item.getAllocatedAmount() : 0;
            if (allocated <= 0) continue;
            
            StateAffectedValues affectedValues = calculateWithStateEffects(
                    task, allocated, entertainmentDecayFactor, currentState
            );
            
            boolean isLowValue = isLowValueTask(task);
            
            double finalHappiness = affectedValues.happiness;
            double finalGrowth = affectedValues.growth;
            
            if (isLowValue && currentState.getDisciplinePenaltyMultiplier() > 1.0) {
                finalHappiness = affectedValues.happiness / currentState.getDisciplinePenaltyMultiplier();
            }
            
            if (isLowValue) {
                lowValueAllocation += allocated;
            }
            
            details.add(AllocationResultDTO.TaskAllocationDetail.builder()
                    .taskId(task.getId())
                    .taskName(task.getName())
                    .taskType(task.getType().getDisplayName())
                    .rewardType(task.getRewardType().getDisplayName())
                    .allocatedAmount(allocated)
                    .happinessContribution(finalHappiness)
                    .growthContribution(finalGrowth)
                    .isLowValue(isLowValue)
                    .build());
            
            totalHappiness += finalHappiness;
            totalGrowth += finalGrowth;
        }
        
        totalHappiness = Math.min(totalHappiness, MAX_HAPPINESS);
        totalGrowth = Math.min(totalGrowth, MAX_GROWTH);
        
        double wasteRate = totalAllocated > 0 ? (lowValueAllocation / totalAllocated) * 100.0 : 0.0;
        
        addStateBasedWarnings(warnings, currentState, typeAllocation, wasteRate, totalGrowth, totalAllocated);
        
        if (entertainmentRatio > ENTERTAINMENT_THRESHOLD_RATIO) {
            warnings.add(String.format("娱乐占比过高(%.1f%%)，快乐值已产生衰减(衰减系数: %.2f)", 
                    entertainmentRatio * 100, entertainmentDecayFactor));
        }
        
        if (isOverdraft) {
            warnings.add("已使用透支额度，请注意控制注意力消耗");
        }
        
        return AllocationResultDTO.builder()
                .date(date)
                .totalAttention(totalAttention)
                .usedAttention(totalAllocated)
                .remainingAttention(totalAttention - totalAllocated)
                .isOverdraft(isOverdraft)
                .happinessValue(totalHappiness)
                .growthValue(totalGrowth)
                .wasteRate(wasteRate)
                .taskDetails(details)
                .warnings(warnings)
                .build();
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
            });
        }
        
        behaviorInertiaService.updateInertiaFromAllocation(typeAllocation, date);
        
        UserState currentState = getCurrentStateEntity(date);
        if (currentState != null) {
            StateEffectResult effects = calculateStateEffects(result, typeAllocation, currentState);
            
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

    private StateAffectedValues calculateWithStateEffects(Task task, 
                                                            int allocated, 
                                                            double entertainmentDecayFactor,
                                                            UserStateDTO state) {
        double baseHappiness = calculateBaseHappiness(task, allocated, entertainmentDecayFactor);
        double baseGrowth = calculateBaseGrowth(task, allocated);
        
        double energyMultiplier = state.getEnergyMultiplier();
        double focusMultiplier = state.getFocusMultiplier();
        double burnoutMultiplier = state.getBurnoutMultiplier();
        
        double adjustedHappiness = baseHappiness * energyMultiplier * burnoutMultiplier;
        double adjustedGrowth = baseGrowth * energyMultiplier;
        
        if (task.getType() == TaskType.LEARNING) {
            adjustedGrowth *= focusMultiplier;
        }
        
        return new StateAffectedValues(adjustedHappiness, adjustedGrowth);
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

    private void addStateBasedWarnings(List<String> warnings,
                                        UserStateDTO state,
                                        Map<TaskType, Integer> typeAllocation,
                                        double wasteRate,
                                        double totalGrowth,
                                        int totalAllocated) {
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

    private StateEffectResult calculateStateEffects(AllocationResultDTO result,
                                                      Map<TaskType, Integer> typeAllocation,
                                                      UserState currentState) {
        double energyChange = 0;
        double focusChange = 0;
        double burnoutChange = 0;
        double disciplineChange = 0;

        int entertainmentAllocation = typeAllocation.getOrDefault(TaskType.ENTERTAINMENT, 0);
        int learningAllocation = typeAllocation.getOrDefault(TaskType.LEARNING, 0);
        int workAllocation = typeAllocation.getOrDefault(TaskType.WORK, 0);
        int totalUsed = result.getUsedAttention();

        if (totalUsed > 80) {
            energyChange -= (totalUsed - 80) * 0.3;
        }

        if (entertainmentAllocation > 40) {
            burnoutChange += 5.0;
            focusChange -= 3;
        }

        if (learningAllocation > 30) {
            disciplineChange += 2.0;
            if (currentState.getDiscipline() > 50) {
                focusChange += 2;
            }
        }

        if (workAllocation > 40) {
            energyChange -= 5;
        }

        if (result.getWasteRate() < 20) {
            disciplineChange += 1;
        }

        if (result.getWasteRate() > 50) {
            if (currentState.getDiscipline() > 40) {
                disciplineChange -= 1;
            }
        }

        return new StateEffectResult(energyChange, focusChange, burnoutChange, disciplineChange);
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

    private record StateAffectedValues(double happiness, double growth) {}

    private record StateEffectResult(double energyChange, double focusChange, 
                                       double burnoutChange, double disciplineChange) {}
}
