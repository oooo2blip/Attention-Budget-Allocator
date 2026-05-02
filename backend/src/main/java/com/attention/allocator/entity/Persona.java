package com.attention.allocator.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "personas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double delayRewardBias;

    @Column(nullable = false)
    private Double stressSensitivity;

    @Column(nullable = false)
    private Double curiosity;

    @Column(nullable = false)
    private Double selfControl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        clampValues();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        clampValues();
    }

    private void clampValues() {
        if (delayRewardBias == null) delayRewardBias = 0.5;
        if (stressSensitivity == null) stressSensitivity = 0.5;
        if (curiosity == null) curiosity = 0.5;
        if (selfControl == null) selfControl = 0.5;
        
        delayRewardBias = Math.max(0.0, Math.min(1.0, delayRewardBias));
        stressSensitivity = Math.max(0.0, Math.min(1.0, stressSensitivity));
        curiosity = Math.max(0.0, Math.min(1.0, curiosity));
        selfControl = Math.max(0.0, Math.min(1.0, selfControl));
    }

    public double getHappinessWeight() {
        double baseHappiness = 1.0;
        baseHappiness += (1.0 - delayRewardBias) * 0.5;
        baseHappiness += (1.0 - stressSensitivity) * 0.3;
        baseHappiness += curiosity * 0.2;
        return baseHappiness;
    }

    public double getGrowthWeight() {
        double baseGrowth = 1.0;
        baseGrowth += delayRewardBias * 0.5;
        baseGrowth += selfControl * 0.4;
        baseGrowth += curiosity * 0.3;
        return baseGrowth;
    }

    public double getBurnoutMultiplier() {
        return 1.0 + stressSensitivity * 1.5;
    }

    public double getBurnoutRecoveryRate() {
        return 1.0 + selfControl * 0.5;
    }

    public double getInertiaBoost() {
        return 0.5 + selfControl * 0.5;
    }

    public double getExplorationBonus() {
        return curiosity * 0.5;
    }

    public double getDelayDiscountFactor() {
        return 0.5 + delayRewardBias * 0.5;
    }
}
