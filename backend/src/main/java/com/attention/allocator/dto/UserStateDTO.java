package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStateDTO {

    private LocalDate date;
    private Double energy;
    private Double focus;
    private Double burnout;
    private Double discipline;
    private Boolean isOverloaded;
    private String energyStatus;
    private String focusStatus;
    private String burnoutStatus;
    private String disciplineStatus;
    private Double energyMultiplier;
    private Double focusMultiplier;
    private Double burnoutMultiplier;
    private Double disciplinePenaltyMultiplier;
}
