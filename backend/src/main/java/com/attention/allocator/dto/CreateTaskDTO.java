package com.attention.allocator.dto;

import com.attention.allocator.enums.RewardType;
import com.attention.allocator.enums.TaskType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateTaskDTO {

    @NotBlank(message = "任务名称不能为空")
    @Size(max = 100, message = "任务名称不能超过100个字符")
    private String name;

    @NotNull(message = "注意力消耗值不能为空")
    @Min(value = 1, message = "注意力消耗值至少为1")
    @Max(value = 100, message = "注意力消耗值最多为100")
    private Integer cost;

    @NotNull(message = "任务类型不能为空")
    private TaskType type;

    @NotNull(message = "回报类型不能为空")
    private RewardType rewardType;

    @DecimalMin(value = "0.1", message = "权重至少为0.1")
    @DecimalMax(value = "5.0", message = "权重最多为5.0")
    private Double weight;
}
