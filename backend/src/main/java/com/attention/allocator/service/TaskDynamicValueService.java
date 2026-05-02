package com.attention.allocator.service;

import com.attention.allocator.dto.DynamicValueDTO;
import com.attention.allocator.entity.TaskUsageHistory;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.repository.TaskUsageHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TaskDynamicValueService {

    private final TaskUsageHistoryRepository usageHistoryRepository;

    private static final double DIMINISHING_RETURN_BASE = 1.0;
    private static final double DIMINISHING_RETURN_PER_DAY = 0.08;
    private static final double DIMINISHING_RETURN_MIN = 0.4;
    private static final double RECOVERY_RATE_PER_DAY = 0.10;
    private static final double RECOVERY_MAX = 1.5;
    private static final int FULL_RECOVERY_DAYS = 7;

    public DynamicValueDTO calculateDynamicValueForType(TaskType taskType, LocalDate date) {
        int consecutiveDays = calculateConsecutiveDays(taskType, date);
        int daysSinceLastUse = calculateDaysSinceLastUse(taskType, date);
        LocalDate lastUsedDate = usageHistoryRepository.findLastUsedDateByTaskType(taskType);

        double diminishingReturn = calculateDiminishingReturn(consecutiveDays);
        double recovery = calculateRecovery(daysSinceLastUse);

        return DynamicValueDTO.create(
                taskType,
                null,
                diminishingReturn,
                recovery,
                consecutiveDays,
                daysSinceLastUse,
                lastUsedDate
        );
    }

    public DynamicValueDTO calculateDynamicValueForTask(Long taskId, TaskType taskType, LocalDate date) {
        int consecutiveDays = calculateConsecutiveDaysForTask(taskId, date);
        int daysSinceLastUse = calculateDaysSinceLastUseForTask(taskId, date);
        LocalDate lastUsedDate = usageHistoryRepository.findLastUsedDateByTaskId(taskId);

        double diminishingReturn = calculateDiminishingReturn(consecutiveDays);
        double recovery = calculateRecovery(daysSinceLastUse);

        return DynamicValueDTO.create(
                taskType,
                taskId,
                diminishingReturn,
                recovery,
                consecutiveDays,
                daysSinceLastUse,
                lastUsedDate
        );
    }

    private double calculateDiminishingReturn(int consecutiveDays) {
        if (consecutiveDays <= 0) {
            return DIMINISHING_RETURN_BASE;
        }
        
        double decay = DIMINISHING_RETURN_BASE - (consecutiveDays * DIMINISHING_RETURN_PER_DAY);
        
        double additionalDecay = 0.0;
        if (consecutiveDays >= 7) {
            additionalDecay = (consecutiveDays - 6) * 0.05;
        }
        
        return Math.max(DIMINISHING_RETURN_MIN, decay - additionalDecay);
    }

    private double calculateRecovery(int daysSinceLastUse) {
        if (daysSinceLastUse <= 0) {
            return 1.0;
        }
        
        if (daysSinceLastUse >= FULL_RECOVERY_DAYS) {
            return RECOVERY_MAX;
        }
        
        return 1.0 + (daysSinceLastUse * RECOVERY_RATE_PER_DAY);
    }

    private int calculateConsecutiveDays(TaskType taskType, LocalDate date) {
        LocalDate checkDate = date.minusDays(1);
        int consecutive = 0;
        
        while (true) {
            Optional<TaskUsageHistory> history = usageHistoryRepository.findByTaskTypeAndDate(taskType, checkDate);
            if (history.isEmpty()) {
                break;
            }
            
            TaskUsageHistory h = history.get();
            if (h.getAllocatedAmount() == null || h.getAllocatedAmount() <= 0) {
                break;
            }
            
            consecutive++;
            checkDate = checkDate.minusDays(1);
            
            if (consecutive > 30) break;
        }
        
        return consecutive;
    }

    private int calculateConsecutiveDaysForTask(Long taskId, LocalDate date) {
        LocalDate checkDate = date.minusDays(1);
        int consecutive = 0;
        
        while (true) {
            Optional<TaskUsageHistory> history = usageHistoryRepository.findByTaskIdAndDate(taskId, checkDate);
            if (history.isEmpty()) {
                break;
            }
            
            TaskUsageHistory h = history.get();
            if (h.getAllocatedAmount() == null || h.getAllocatedAmount() <= 0) {
                break;
            }
            
            consecutive++;
            checkDate = checkDate.minusDays(1);
            
            if (consecutive > 30) break;
        }
        
        return consecutive;
    }

    private int calculateDaysSinceLastUse(TaskType taskType, LocalDate date) {
        LocalDate lastUsed = usageHistoryRepository.findLastUsedDateByTaskType(taskType);
        if (lastUsed == null) {
            return 30;
        }
        
        LocalDate checkDate = date.minusDays(1);
        if (lastUsed.isAfter(checkDate)) {
            return 0;
        }
        
        return (int) ChronoUnit.DAYS.between(lastUsed, checkDate);
    }

    private int calculateDaysSinceLastUseForTask(Long taskId, LocalDate date) {
        LocalDate lastUsed = usageHistoryRepository.findLastUsedDateByTaskId(taskId);
        if (lastUsed == null) {
            return 30;
        }
        
        LocalDate checkDate = date.minusDays(1);
        if (lastUsed.isAfter(checkDate)) {
            return 0;
        }
        
        return (int) ChronoUnit.DAYS.between(lastUsed, checkDate);
    }

    @Transactional
    public void recordTaskUsage(Long taskId, TaskType taskType, LocalDate date, int allocatedAmount) {
        if (allocatedAmount <= 0) return;
        
        Optional<TaskUsageHistory> existing = usageHistoryRepository.findByTaskTypeAndDate(taskType, date);
        
        TaskUsageHistory history;
        if (existing.isPresent()) {
            history = existing.get();
            history.setAllocatedAmount(history.getAllocatedAmount() + allocatedAmount);
        } else {
            int consecutiveDays = calculateConsecutiveDays(taskType, date);
            int daysSinceLastUse = calculateDaysSinceLastUse(taskType, date);
            
            history = TaskUsageHistory.builder()
                    .taskType(taskType)
                    .taskId(taskId)
                    .date(date)
                    .allocatedAmount(allocatedAmount)
                    .consecutiveDays(consecutiveDays + 1)
                    .daysSinceLastUse(daysSinceLastUse)
                    .build();
        }
        
        usageHistoryRepository.save(history);
    }

    @Transactional
    public void recordTypeUsage(TaskType taskType, LocalDate date, int allocatedAmount) {
        if (allocatedAmount <= 0) return;
        
        Optional<TaskUsageHistory> existing = usageHistoryRepository.findByTaskTypeAndDate(taskType, date);
        
        TaskUsageHistory history;
        if (existing.isPresent()) {
            history = existing.get();
            history.setAllocatedAmount(history.getAllocatedAmount() + allocatedAmount);
        } else {
            int consecutiveDays = calculateConsecutiveDays(taskType, date);
            int daysSinceLastUse = calculateDaysSinceLastUse(taskType, date);
            
            history = TaskUsageHistory.builder()
                    .taskType(taskType)
                    .taskId(-1L)
                    .date(date)
                    .allocatedAmount(allocatedAmount)
                    .consecutiveDays(consecutiveDays + 1)
                    .daysSinceLastUse(daysSinceLastUse)
                    .build();
        }
        
        usageHistoryRepository.save(history);
    }

    public Map<TaskType, DynamicValueDTO> getAllTypeDynamicValues(LocalDate date) {
        Map<TaskType, DynamicValueDTO> values = new EnumMap<>(TaskType.class);
        
        for (TaskType type : TaskType.values()) {
            values.put(type, calculateDynamicValueForType(type, date));
        }
        
        return values;
    }

    public DynamicValueDTO getDiminishingReturnInfo(TaskType taskType) {
        LocalDate today = LocalDate.now();
        return calculateDynamicValueForType(taskType, today);
    }

    public List<DynamicValueDTO> getTypeUsageTrend(TaskType taskType, int days) {
        List<DynamicValueDTO> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            trend.add(calculateDynamicValueForType(taskType, date));
        }
        
        return trend;
    }
}
