package com.attention.allocator.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AllocationItemDTO {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotNull(message = "分配数量不能为空")
    @Min(value = 0, message = "分配数量不能为负数")
    @Max(value = 100, message = "分配数量最多为100")
    private Integer allocatedAmount;
}
