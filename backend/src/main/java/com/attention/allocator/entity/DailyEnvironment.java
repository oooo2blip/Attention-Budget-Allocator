package com.attention.allocator.entity;

import com.attention.allocator.enums.WorkloadLevel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_environments", uniqueConstraints = {
    @UniqueConstraint(columnNames = "date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DailyEnvironment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkloadLevel workload;

    @Column(nullable = false)
    private Double moodBase;

    @Column(nullable = false)
    private Double interruption;

    @Column(nullable = false)
    private Double sleepQuality;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        setDefaultValues();
        clampValues();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        clampValues();
    }

    private void setDefaultValues() {
        if (workload == null) workload = WorkloadLevel.MEDIUM;
        if (moodBase == null) moodBase = 0.0;
        if (interruption == null) interruption = 0.3;
        if (sleepQuality == null) sleepQuality = 0.7;
    }

    private void clampValues() {
        if (moodBase != null) {
            moodBase = Math.max(-1.0, Math.min(1.0, moodBase));
        }
        if (interruption != null) {
            interruption = Math.max(0.0, Math.min(1.0, interruption));
        }
        if (sleepQuality != null) {
            sleepQuality = Math.max(0.0, Math.min(1.0, sleepQuality));
        }
    }

    public double getFocusReductionFromInterruption() {
        return interruption * 0.4;
    }

    public double getRecoveryMultiplierFromSleep() {
        return 0.5 + sleepQuality * 0.5;
    }

    public double getHappinessModifier() {
        return moodBase * 20.0;
    }

    public String getWorkloadDescription() {
        return switch (workload) {
            case LOW -> "今日工作压力较低，精力消耗较少";
            case MEDIUM -> "今日工作压力适中";
            case HIGH -> "今日工作压力较高，注意精力管理";
        };
    }

    public String getInterruptionDescription() {
        if (interruption < 0.3) {
            return "今日环境干扰少，适合专注工作";
        } else if (interruption < 0.6) {
            return "今日有一定干扰，注意时间管理";
        } else {
            return "今日干扰较多，专注效率可能下降";
        }
    }

    public String getSleepDescription() {
        if (sleepQuality >= 0.8) {
            return "昨晚睡眠质量很好，精力恢复充分";
        } else if (sleepQuality >= 0.5) {
            return "昨晚睡眠质量一般";
        } else {
            return "昨晚睡眠质量较差，注意休息";
        }
    }

    public String getMoodDescription() {
        if (moodBase > 0.3) {
            return "今日心情偏积极";
        } else if (moodBase < -0.3) {
            return "今日心情偏低落";
        } else {
            return "今日心情平稳";
        }
    }
}
