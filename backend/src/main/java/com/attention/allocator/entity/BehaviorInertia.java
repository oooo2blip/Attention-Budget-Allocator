package com.attention.allocator.entity;

import com.attention.allocator.enums.TaskType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "behavior_inertia")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BehaviorInertia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType taskType;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false)
    private Integer consecutiveDays;

    @Column(nullable = false)
    private LocalDate lastActiveDate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (weight == null) weight = 0.5;
        if (consecutiveDays == null) consecutiveDays = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void incrementConsecutive(LocalDate date) {
        this.consecutiveDays++;
        this.lastActiveDate = date;
        this.weight = Math.min(1.0, this.weight + 0.1);
    }

    public void resetConsecutive() {
        this.consecutiveDays = 0;
        this.weight = Math.max(0.0, this.weight - 0.2);
    }

    public double getInertiaBonus() {
        double baseBonus = this.weight;
        if (this.consecutiveDays >= 7) {
            baseBonus += 0.3;
        } else if (this.consecutiveDays >= 3) {
            baseBonus += 0.15;
        }
        return Math.min(1.5, baseBonus);
    }

    public double getResistanceToChange() {
        if (this.consecutiveDays <= 0) return 0.0;
        if (this.consecutiveDays >= 14) return 0.6;
        if (this.consecutiveDays >= 7) return 0.4;
        if (this.consecutiveDays >= 3) return 0.2;
        return 0.1;
    }
}
