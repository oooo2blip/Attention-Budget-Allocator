package com.attention.allocator.dto;

import com.attention.allocator.enums.TaskType;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DynamicValueDTO {

    private TaskType taskType;
    private Long taskId;
    private Double dynamicValueFactor;
    private Double diminishingReturnFactor;
    private Double recoveryFactor;
    private Integer consecutiveDays;
    private Integer daysSinceLastUse;
    private String description;
    private LocalDate lastUsedDate;

    public static DynamicValueDTO create(TaskType taskType, Long taskId,
                                           double diminishingReturn, double recovery,
                                           int consecutiveDays, int daysSinceLastUse,
                                           LocalDate lastUsedDate) {
        double totalFactor = diminishingReturn * recovery;
        String desc = generateDescription(consecutiveDays, daysSinceLastUse, diminishingReturn, recovery);
        
        return DynamicValueDTO.builder()
                .taskType(taskType)
                .taskId(taskId)
                .dynamicValueFactor(totalFactor)
                .diminishingReturnFactor(diminishingReturn)
                .recoveryFactor(recovery)
                .consecutiveDays(consecutiveDays)
                .daysSinceLastUse(daysSinceLastUse)
                .description(desc)
                .lastUsedDate(lastUsedDate)
                .build();
    }

    private static String generateDescription(int consecutiveDays, int daysSinceLastUse,
                                                double diminishingReturn, double recovery) {
        StringBuilder desc = new StringBuilder();
        
        if (consecutiveDays >= 7) {
            desc.append("已连续").append(consecutiveDays).append("天执行，收益显著递减");
        } else if (consecutiveDays >= 3) {
            desc.append("已连续").append(consecutiveDays).append("天执行，收益逐渐递减");
        } else if (consecutiveDays > 0) {
            desc.append("已连续").append(consecutiveDays).append("天执行");
        }
        
        if (daysSinceLastUse >= 7) {
            if (desc.length() > 0) desc.append("；");
            desc.append("已间隔").append(daysSinceLastUse).append("天未执行，新鲜感完全恢复");
        } else if (daysSinceLastUse >= 3) {
            if (desc.length() > 0) desc.append("；");
            desc.append("已间隔").append(daysSinceLastUse).append("天未执行，新鲜感部分恢复");
        }
        
        if (desc.length() == 0) {
            desc.append("动态价值状态正常");
        }
        
        return desc.toString();
    }
}
