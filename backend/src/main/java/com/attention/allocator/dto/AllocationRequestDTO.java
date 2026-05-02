package com.attention.allocator.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class AllocationRequestDTO {

    private LocalDate date;

    private Long personaId;

    private Boolean generateExplanations;

    @NotEmpty(message = "分配项不能为空")
    private List<AllocationItemDTO> allocations;
}
