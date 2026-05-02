package com.attention.allocator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersonaDTO {

    private Long id;
    private String name;
    private Double delayRewardBias;
    private Double stressSensitivity;
    private Double curiosity;
    private Double selfControl;
    private Double happinessWeight;
    private Double growthWeight;
    private Double burnoutMultiplier;
    private Double burnoutRecoveryRate;
    private String description;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreatePersonaDTO {
        private String name;
        private Double delayRewardBias;
        private Double stressSensitivity;
        private Double curiosity;
        private Double selfControl;
    }

    public static PersonaDTO fromEntity(com.attention.allocator.entity.Persona persona) {
        return PersonaDTO.builder()
                .id(persona.getId())
                .name(persona.getName())
                .delayRewardBias(persona.getDelayRewardBias())
                .stressSensitivity(persona.getStressSensitivity())
                .curiosity(persona.getCuriosity())
                .selfControl(persona.getSelfControl())
                .happinessWeight(persona.getHappinessWeight())
                .growthWeight(persona.getGrowthWeight())
                .burnoutMultiplier(persona.getBurnoutMultiplier())
                .burnoutRecoveryRate(persona.getBurnoutRecoveryRate())
                .description(generateDescription(persona))
                .build();
    }

    private static String generateDescription(com.attention.allocator.entity.Persona persona) {
        StringBuilder desc = new StringBuilder();
        
        if (persona.getDelayRewardBias() > 0.7) {
            desc.append("长期导向型");
        } else if (persona.getDelayRewardBias() < 0.3) {
            desc.append("即时享受型");
        } else {
            desc.append("平衡型");
        }
        
        desc.append("，");
        
        if (persona.getStressSensitivity() > 0.7) {
            desc.append("压力敏感");
        } else if (persona.getStressSensitivity() < 0.3) {
            desc.append("抗压能力强");
        } else {
            desc.append("压力耐受一般");
        }
        
        desc.append("，");
        
        if (persona.getCuriosity() > 0.7) {
            desc.append("探索欲强");
        } else if (persona.getCuriosity() < 0.3) {
            desc.append("偏好稳定");
        } else {
            desc.append("探索欲适中");
        }
        
        desc.append("，");
        
        if (persona.getSelfControl() > 0.7) {
            desc.append("自控力强");
        } else if (persona.getSelfControl() < 0.3) {
            desc.append("自控力较弱");
        } else {
            desc.append("自控力适中");
        }
        
        return desc.toString();
    }
}
