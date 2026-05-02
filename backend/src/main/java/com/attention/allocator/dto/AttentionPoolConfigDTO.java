package com.attention.allocator.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttentionPoolConfigDTO {

    @NotNull(message = "总注意力值不能为空")
    @Min(value = 50, message = "总注意力值至少为50")
    @Max(value = 200, message = "总注意力值最多为200")
    private Integer totalAttention;

    @NotNull(message = "是否允许透支不能为空")
    private Boolean allowOverdraft;
}
