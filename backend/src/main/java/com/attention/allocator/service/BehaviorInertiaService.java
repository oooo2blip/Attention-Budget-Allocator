package com.attention.allocator.service;

import com.attention.allocator.dto.BehaviorInertiaDTO;
import com.attention.allocator.entity.BehaviorInertia;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.repository.BehaviorInertiaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BehaviorInertiaService {

    private final BehaviorInertiaRepository behaviorInertiaRepository;

    private static final double INERTIA_DECAY_RATE = 0.05;
    private static final double MAX_INERTIA_WEIGHT = 1.0;
    private static final int CONSECUTIVE_DAYS_THRESHOLD = 3;

    public BehaviorInertiaDTO.InertiaAnalysis getInertiaAnalysis() {
        List<BehaviorInertia> inertias = behaviorInertiaRepository.findAllByOrderByWeightDesc();
        
        if (inertias.isEmpty()) {
            initializeDefaultInertias();
            inertias = behaviorInertiaRepository.findAllByOrderByWeightDesc();
        }
        
        List<BehaviorInertiaDTO> dtoList = new ArrayList<>();
        Map<String, Double> typeDistribution = new HashMap<>();
        String dominantBehavior = null;
        double maxWeight = 0;
        
        for (BehaviorInertia inertia : inertias) {
            BehaviorInertiaDTO dto = convertToDTO(inertia);
            dtoList.add(dto);
            
            typeDistribution.put(inertia.getTaskType().name(), inertia.getWeight());
            
            if (inertia.getWeight() > maxWeight) {
                maxWeight = inertia.getWeight();
                dominantBehavior = inertia.getTaskType().getDisplayName();
            }
        }
        
        List<String> suggestions = generateInertiaSuggestions(inertias);
        
        return BehaviorInertiaDTO.InertiaAnalysis.builder()
                .inertias(dtoList)
                .dominantBehavior(dominantBehavior)
                .dominantBehaviorWeight(maxWeight)
                .typeDistribution(typeDistribution)
                .suggestions(suggestions)
                .build();
    }

    @Transactional
    public void updateInertiaFromAllocation(Map<TaskType, Integer> typeAllocation, LocalDate date) {
        List<BehaviorInertia> allInertias = getAllOrCreateInertias();
        
        for (BehaviorInertia inertia : allInertias) {
            TaskType type = inertia.getTaskType();
            Integer allocation = typeAllocation.getOrDefault(type, 0);
            
            if (allocation > 0) {
                if (inertia.getLastActiveDate() == null || 
                    !inertia.getLastActiveDate().equals(date.minusDays(1))) {
                    inertia.setConsecutiveDays(1);
                } else {
                    inertia.incrementConsecutive(date);
                }
                inertia.setLastActiveDate(date);
            } else {
                if (inertia.getLastActiveDate() != null && 
                    inertia.getLastActiveDate().equals(date.minusDays(1))) {
                    inertia.resetConsecutive();
                } else {
                    double newWeight = inertia.getWeight() - INERTIA_DECAY_RATE;
                    inertia.setWeight(Math.max(0, newWeight));
                }
            }
        }
        
        behaviorInertiaRepository.saveAll(allInertias);
    }

    public double getInertiaBonusForType(TaskType taskType) {
        Optional<BehaviorInertia> inertiaOpt = behaviorInertiaRepository.findByTaskType(taskType);
        return inertiaOpt.map(BehaviorInertia::getInertiaBonus).orElse(0.5);
    }

    public double getResistanceForType(TaskType taskType) {
        Optional<BehaviorInertia> inertiaOpt = behaviorInertiaRepository.findByTaskType(taskType);
        return inertiaOpt.map(BehaviorInertia::getResistanceToChange).orElse(0.0);
    }

    public Map<TaskType, Double> getInertiaAdjustedProbabilities(Set<TaskType> availableTypes) {
        List<BehaviorInertia> allInertias = getAllOrCreateInertias();
        Map<TaskType, Double> probabilities = new HashMap<>();
        
        double totalWeight = 0;
        for (BehaviorInertia inertia : allInertias) {
            if (availableTypes.contains(inertia.getTaskType())) {
                double adjustedWeight = inertia.getWeight() * (1 + inertia.getInertiaBonus());
                probabilities.put(inertia.getTaskType(), adjustedWeight);
                totalWeight += adjustedWeight;
            }
        }
        
        if (totalWeight > 0) {
            for (TaskType type : probabilities.keySet()) {
                probabilities.put(type, probabilities.get(type) / totalWeight);
            }
        }
        
        return probabilities;
    }

    private List<BehaviorInertia> getAllOrCreateInertias() {
        List<BehaviorInertia> inertias = behaviorInertiaRepository.findAllByOrderByWeightDesc();
        
        if (inertias.isEmpty()) {
            initializeDefaultInertias();
            inertias = behaviorInertiaRepository.findAllByOrderByWeightDesc();
        }
        
        return inertias;
    }

    private void initializeDefaultInertias() {
        List<BehaviorInertia> defaultInertias = new ArrayList<>();
        
        for (TaskType type : TaskType.values()) {
            BehaviorInertia inertia = BehaviorInertia.builder()
                    .taskType(type)
                    .weight(0.25)
                    .consecutiveDays(0)
                    .lastActiveDate(null)
                    .build();
            defaultInertias.add(inertia);
        }
        
        behaviorInertiaRepository.saveAll(defaultInertias);
    }

    private List<String> generateInertiaSuggestions(List<BehaviorInertia> inertias) {
        List<String> suggestions = new ArrayList<>();
        
        for (BehaviorInertia inertia : inertias) {
            if (inertia.getTaskType() == TaskType.ENTERTAINMENT && 
                inertia.getConsecutiveDays() >= CONSECUTIVE_DAYS_THRESHOLD) {
                suggestions.add(String.format(
                    "您已连续%d天进行娱乐活动，建议适当增加学习或工作内容",
                    inertia.getConsecutiveDays()
                ));
            }
            
            if (inertia.getTaskType() == TaskType.LEARNING && 
                inertia.getConsecutiveDays() >= 7) {
                suggestions.add(String.format(
                    "太棒了！您已连续%d天坚持学习，自律惯性正在增强",
                    inertia.getConsecutiveDays()
                ));
            }
            
            if (inertia.getTaskType() == TaskType.WORK && 
                inertia.getConsecutiveDays() >= 5) {
                suggestions.add("连续工作较多，注意劳逸结合");
            }
        }
        
        return suggestions;
    }

    private BehaviorInertiaDTO convertToDTO(BehaviorInertia inertia) {
        return BehaviorInertiaDTO.builder()
                .taskType(inertia.getTaskType().name())
                .taskTypeName(inertia.getTaskType().getDisplayName())
                .weight(inertia.getWeight())
                .consecutiveDays(inertia.getConsecutiveDays())
                .lastActiveDate(inertia.getLastActiveDate())
                .inertiaBonus(inertia.getInertiaBonus())
                .resistanceToChange(inertia.getResistanceToChange())
                .build();
    }
}
