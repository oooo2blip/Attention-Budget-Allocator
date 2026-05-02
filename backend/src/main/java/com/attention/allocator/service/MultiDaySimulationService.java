package com.attention.allocator.service;

import com.attention.allocator.dto.*;
import com.attention.allocator.entity.*;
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
public class MultiDaySimulationService {

    private final AllocationCalculatorService allocationCalculatorService;
    private final StateService stateService;
    private final BehaviorInertiaService behaviorInertiaService;
    private final OverloadService overloadService;
    private final TaskRepository taskRepository;
    private final AttentionPoolRepository attentionPoolRepository;
    private final UserStateRepository userStateRepository;

    private static final double NATURAL_ENERGY_RECOVERY = 5.0;
    private static final double NATURAL_BURNOUT_RECOVERY = 3.0;
    private static final double OVERTIME_BURNOUT_INCREASE = 8.0;
    private static final double LEARNING_DISCIPLINE_INCREASE = 2.0;
    private static final double ENTERTAINMENT_BURNOUT_INCREASE = 5.0;

    @Transactional
    public SimulationDTO.SimulationResult simulateDays(SimulationDTO.SimulationRequest request) {
        int days = request.getDays() != null ? request.getDays() : 7;
        LocalDate startDate = request.getStartDate() != null 
                ? request.getStartDate() 
                : LocalDate.now().plusDays(1);
        boolean useInertia = request.getUseBehaviorInertia() != null 
                ? request.getUseBehaviorInertia() 
                : true;

        List<Task> allTasks = taskRepository.findAll();
        Map<Long, Task> taskMap = allTasks.stream()
                .collect(Collectors.toMap(Task::getId, t -> t));

        AttentionPool defaultPool = attentionPoolRepository.findTopByOrderByDateDesc()
                .orElse(AttentionPool.builder()
                        .totalAttention(100)
                        .allowOverdraft(false)
                        .date(LocalDate.now())
                        .build());

        UserState initialState = getOrCreateSimulationState(startDate);
        UserStateDTO initialStateDTO = stateService.convertToDTO(initialState);

        List<SimulationDTO.DailySimulationResult> dailyResults = new ArrayList<>();
        List<StateTrendDTO> stateTrends = new ArrayList<>();
        UserState currentState = initialState;
        int consecutiveOvertimeDays = 0;

        double totalHappiness = 0;
        double totalGrowth = 0;
        double totalWasteRate = 0;

        for (int i = 0; i < days; i++) {
            LocalDate simulationDate = startDate.plusDays(i);
            
            UserStateDTO dayInitialState = stateService.convertToDTO(currentState);
            
            List<AllocationItemDTO> dayAllocations = request.getBaseAllocations() != null 
                    ? request.getBaseAllocations() 
                    : generateDefaultAllocations(allTasks, useInertia, currentState);

            AllocationRequestDTO allocationRequest = AllocationRequestDTO.builder()
                    .date(simulationDate)
                    .allocations(dayAllocations)
                    .build();

            AllocationResultDTO baseResult = allocationCalculatorService.simulateAllocation(allocationRequest);
            
            Map<TaskType, Integer> typeAllocation = calculateTypeAllocation(dayAllocations, taskMap);
            
            StateEffectResult stateEffects = calculateStateEffects(
                    baseResult, typeAllocation, currentState, consecutiveOvertimeDays
            );

            OverloadService.OverloadCheckResult overloadResult = overloadService.checkOverload(
                    defaultPool.getTotalAttention(),
                    baseResult.getUsedAttention(),
                    baseResult.getWasteRate() / 100.0,
                    currentState,
                    consecutiveOvertimeDays,
                    typeAllocation
            );

            if (overloadResult.isOverloaded()) {
                baseResult = applyOverloadToResult(baseResult, overloadResult);
                currentState = applyOverloadToState(currentState, overloadResult);
            }

            UserState nextState = calculateNextState(currentState, stateEffects, baseResult);
            nextState.clampValues();

            if (baseResult.getUsedAttention() > defaultPool.getTotalAttention() * 0.9) {
                consecutiveOvertimeDays++;
            } else {
                consecutiveOvertimeDays = Math.max(0, consecutiveOvertimeDays - 1);
            }

            List<String> dayWarnings = new ArrayList<>(baseResult.getWarnings());
            if (overloadResult.isOverloaded()) {
                dayWarnings.add(0, "⚠️ 系统检测到过载状态：" + String.join("；", overloadResult.getOverloadReasons()));
            }

            SimulationDTO.DailySimulationResult dailyResult = SimulationDTO.DailySimulationResult.builder()
                    .date(simulationDate)
                    .totalAttention(defaultPool.getTotalAttention())
                    .usedAttention(baseResult.getUsedAttention())
                    .happinessValue(baseResult.getHappinessValue())
                    .growthValue(baseResult.getGrowthValue())
                    .wasteRate(baseResult.getWasteRate())
                    .initialState(dayInitialState)
                    .finalState(stateService.convertToDTO(nextState))
                    .warnings(dayWarnings)
                    .isOverloaded(overloadResult.isOverloaded())
                    .overloadReason(overloadResult.isOverloaded() 
                            ? String.join("；", overloadResult.getOverloadReasons()) 
                            : null)
                    .build();

            dailyResults.add(dailyResult);

            StateTrendDTO trend = StateTrendDTO.builder()
                    .date(simulationDate)
                    .energy(nextState.getEnergy())
                    .focus(nextState.getFocus())
                    .burnout(nextState.getBurnout())
                    .discipline(nextState.getDiscipline())
                    .energyDelta(nextState.getEnergy() - currentState.getEnergy())
                    .focusDelta(nextState.getFocus() - currentState.getFocus())
                    .burnoutDelta(nextState.getBurnout() - currentState.getBurnout())
                    .disciplineDelta(nextState.getDiscipline() - currentState.getDiscipline())
                    .build();
            stateTrends.add(trend);

            totalHappiness += baseResult.getHappinessValue();
            totalGrowth += baseResult.getGrowthValue();
            totalWasteRate += baseResult.getWasteRate();

            currentState = nextState;
        }

        List<String> majorWarnings = generateMajorWarnings(dailyResults, stateTrends);
        Map<String, Object> summary = generateSimulationSummary(
                totalHappiness, totalGrowth, totalWasteRate, days, dailyResults
        );

        return SimulationDTO.SimulationResult.builder()
                .startDate(startDate)
                .endDate(startDate.plusDays(days - 1))
                .totalDays(days)
                .dailyResults(dailyResults)
                .initialState(initialStateDTO)
                .finalState(stateService.convertToDTO(currentState))
                .totalHappiness(totalHappiness)
                .totalGrowth(totalGrowth)
                .avgWasteRate(totalWasteRate / days)
                .stateTrends(stateTrends)
                .majorWarnings(majorWarnings)
                .summary(summary)
                .build();
    }

    private UserState getOrCreateSimulationState(LocalDate date) {
        Optional<UserState> existingState = userStateRepository.findPreviousState(date);
        if (existingState.isPresent()) {
            UserState state = existingState.get();
            UserState newState = new UserState();
            newState.setDate(date);
            newState.setEnergy(state.getEnergy() + NATURAL_ENERGY_RECOVERY);
            newState.setFocus(state.getFocus());
            newState.setBurnout(Math.max(0, state.getBurnout() - NATURAL_BURNOUT_RECOVERY));
            newState.setDiscipline(state.getDiscipline());
            newState.setIsOverloaded(false);
            newState.clampValues();
            return newState;
        }
        
        return UserState.builder()
                .date(date)
                .energy(80.0)
                .focus(60.0)
                .burnout(10.0)
                .discipline(30.0)
                .isOverloaded(false)
                .build();
    }

    private List<AllocationItemDTO> generateDefaultAllocations(List<Task> tasks, 
                                                                  boolean useInertia,
                                                                  UserState currentState) {
        List<AllocationItemDTO> allocations = new ArrayList<>();
        
        if (tasks.isEmpty()) {
            return allocations;
        }

        Map<TaskType, List<Task>> tasksByType = tasks.stream()
                .collect(Collectors.groupingBy(Task::getType));

        int totalAttention = 100;
        int remaining = totalAttention;

        for (TaskType type : TaskType.values()) {
            List<Task> typeTasks = tasksByType.getOrDefault(type, new ArrayList<>());
            if (typeTasks.isEmpty()) continue;

            double typeRatio;
            if (useInertia) {
                double inertiaBonus = behaviorInertiaService.getInertiaBonusForType(type);
                typeRatio = switch (type) {
                    case LEARNING -> 0.25 * (1 + inertiaBonus * 0.5);
                    case WORK -> 0.30 * (1 + inertiaBonus * 0.3);
                    case ENTERTAINMENT -> 0.30 * (1 + inertiaBonus * 0.4);
                    case SOCIAL -> 0.15 * (1 + inertiaBonus * 0.2);
                };
            } else {
                typeRatio = switch (type) {
                    case LEARNING -> 0.25;
                    case WORK -> 0.30;
                    case ENTERTAINMENT -> 0.30;
                    case SOCIAL -> 0.15;
                };
            }

            int typeAllocation = (int) (totalAttention * typeRatio);
            int perTask = typeAllocation / Math.max(1, typeTasks.size());

            for (Task task : typeTasks) {
                if (remaining <= 0) break;
                int allocated = Math.min(perTask, remaining);
                if (allocated > 0) {
                    allocations.add(AllocationItemDTO.builder()
                            .taskId(task.getId())
                            .allocatedAmount(allocated)
                            .build());
                    remaining -= allocated;
                }
            }
        }

        return allocations;
    }

    private Map<TaskType, Integer> calculateTypeAllocation(List<AllocationItemDTO> allocations,
                                                              Map<Long, Task> taskMap) {
        Map<TaskType, Integer> typeAllocation = new EnumMap<>(TaskType.class);
        
        for (AllocationItemDTO item : allocations) {
            Task task = taskMap.get(item.getTaskId());
            if (task != null && item.getAllocatedAmount() != null) {
                typeAllocation.merge(task.getType(), item.getAllocatedAmount(), Integer::sum);
            }
        }
        
        return typeAllocation;
    }

    private StateEffectResult calculateStateEffects(AllocationResultDTO result,
                                                      Map<TaskType, Integer> typeAllocation,
                                                      UserState currentState,
                                                      int consecutiveOvertimeDays) {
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
            burnoutChange += ENTERTAINMENT_BURNOUT_INCREASE;
            focusChange -= 3;
        }

        if (learningAllocation > 30) {
            disciplineChange += LEARNING_DISCIPLINE_INCREASE;
            if (currentState.getDiscipline() > 50) {
                focusChange += 2;
            }
        }

        if (workAllocation > 40) {
            energyChange -= 5;
            if (consecutiveOvertimeDays > 0) {
                burnoutChange += OVERTIME_BURNOUT_INCREASE;
            }
        }

        if (result.getWasteRate() < 20) {
            disciplineChange += 1;
        }

        if (result.getWasteRate() > 50) {
            if (currentState.getDiscipline() > 40) {
                disciplineChange -= 1;
            }
        }

        return StateEffectResult.builder()
                .energyChange(energyChange)
                .focusChange(focusChange)
                .burnoutChange(burnoutChange)
                .disciplineChange(disciplineChange)
                .build();
    }

    private UserState calculateNextState(UserState currentState,
                                           StateEffectResult effects,
                                           AllocationResultDTO result) {
        UserState nextState = new UserState();
        nextState.setDate(currentState.getDate().plusDays(1));

        double baseEnergyRecovery = currentState.getBurnout() > 50 ? 2 : NATURAL_ENERGY_RECOVERY;
        double baseBurnoutRecovery = currentState.getEnergy() > 50 ? NATURAL_BURNOUT_RECOVERY : 1;

        nextState.setEnergy(currentState.getEnergy() + baseEnergyRecovery + effects.getEnergyChange());
        nextState.setFocus(currentState.getFocus() + effects.getFocusChange());
        nextState.setBurnout(Math.max(0, currentState.getBurnout() - baseBurnoutRecovery + effects.getBurnoutChange()));
        nextState.setDiscipline(currentState.getDiscipline() + effects.getDisciplineChange());
        nextState.setIsOverloaded(false);

        return nextState;
    }

    private AllocationResultDTO applyOverloadToResult(AllocationResultDTO result,
                                                        OverloadService.OverloadCheckResult overload) {
        return AllocationResultDTO.builder()
                .date(result.getDate())
                .totalAttention(result.getTotalAttention())
                .usedAttention(result.getUsedAttention())
                .remainingAttention(result.getRemainingAttention())
                .isOverdraft(result.getIsOverdraft())
                .happinessValue(Math.max(0, result.getHappinessValue() - overload.getHappinessDrop()))
                .growthValue(result.getGrowthValue() * overload.getGrowthMultiplier())
                .wasteRate(result.getWasteRate())
                .taskDetails(result.getTaskDetails())
                .warnings(result.getWarnings())
                .build();
    }

    private UserState applyOverloadToState(UserState state,
                                             OverloadService.OverloadCheckResult overload) {
        state.setEnergy(Math.max(0, state.getEnergy() - overload.getEnergyDrop()));
        state.setIsOverloaded(true);
        return state;
    }

    private List<String> generateMajorWarnings(List<SimulationDTO.DailySimulationResult> dailyResults,
                                                 List<StateTrendDTO> stateTrends) {
        List<String> warnings = new ArrayList<>();

        long overloadDays = dailyResults.stream()
                .filter(SimulationDTO.DailySimulationResult::getIsOverloaded)
                .count();
        
        if (overloadDays >= 2) {
            warnings.add(String.format("⚠️ 模拟期间有%d天出现过载状态，请注意精力管理", overloadDays));
        }

        if (!stateTrends.isEmpty()) {
            StateTrendDTO lastTrend = stateTrends.get(stateTrends.size() - 1);
            
            if (lastTrend.getBurnout() > 70) {
                warnings.add("🚨 倦怠值过高，建议立即调整分配策略，增加休息时间");
            }
            
            if (lastTrend.getEnergy() < 30) {
                warnings.add("⚠️ 精力值严重不足，需要安排充分休息");
            }

            double burnoutChange = lastTrend.getBurnoutDelta() != null ? lastTrend.getBurnoutDelta() : 0;
            if (burnoutChange > 10) {
                warnings.add("📈 倦怠值呈快速上升趋势，长期健康风险增加");
            }
        }

        double avgWaste = dailyResults.stream()
                .mapToDouble(SimulationDTO.DailySimulationResult::getWasteRate)
                .average()
                .orElse(0);
        
        if (avgWaste > 40) {
            warnings.add(String.format("💡 平均浪费率为%.1f%%，建议减少低价值活动", avgWaste));
        }

        return warnings;
    }

    private Map<String, Object> generateSimulationSummary(double totalHappiness,
                                                            double totalGrowth,
                                                            double totalWasteRate,
                                                            int days,
                                                            List<SimulationDTO.DailySimulationResult> dailyResults) {
        Map<String, Object> summary = new HashMap<>();
        
        summary.put("totalDays", days);
        summary.put("avgHappinessPerDay", totalHappiness / days);
        summary.put("avgGrowthPerDay", totalGrowth / days);
        summary.put("avgWasteRate", totalWasteRate / days);
        
        long overloadDays = dailyResults.stream()
                .filter(SimulationDTO.DailySimulationResult::getIsOverloaded)
                .count();
        summary.put("overloadDays", overloadDays);
        summary.put("overloadRatio", (double) overloadDays / days);
        
        return summary;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    private static class StateEffectResult {
        private double energyChange;
        private double focusChange;
        private double burnoutChange;
        private double disciplineChange;
    }
}
