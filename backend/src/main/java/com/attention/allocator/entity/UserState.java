package com.attention.allocator.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_states", uniqueConstraints = {
    @UniqueConstraint(columnNames = "date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Double energy;

    @Column(nullable = false)
    private Double focus;

    @Column(nullable = false)
    private Double burnout;

    @Column(nullable = false)
    private Double discipline;

    @Column(nullable = false)
    private Boolean isOverloaded;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (energy == null) energy = 80.0;
        if (focus == null) focus = 60.0;
        if (burnout == null) burnout = 10.0;
        if (discipline == null) discipline = 30.0;
        if (isOverloaded == null) isOverloaded = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void clampValues() {
        this.energy = Math.max(0.0, Math.min(100.0, this.energy));
        this.focus = Math.max(0.0, Math.min(100.0, this.focus));
        this.burnout = Math.max(0.0, Math.min(100.0, this.burnout));
        this.discipline = Math.max(0.0, Math.min(100.0, this.discipline));
    }

    public double getEnergyMultiplier() {
        if (energy >= 80) return 1.0;
        if (energy >= 60) return 0.9;
        if (energy >= 40) return 0.75;
        if (energy >= 20) return 0.55;
        return 0.3;
    }

    public double getFocusMultiplier() {
        if (focus >= 80) return 1.3;
        if (focus >= 60) return 1.1;
        if (focus >= 40) return 1.0;
        if (focus >= 20) return 0.9;
        return 0.75;
    }

    public double getBurnoutMultiplier() {
        if (burnout >= 80) return 0.4;
        if (burnout >= 60) return 0.6;
        if (burnout >= 40) return 0.8;
        return 1.0;
    }

    public double getDisciplinePenaltyMultiplier() {
        if (discipline >= 80) return 2.5;
        if (discipline >= 60) return 1.8;
        if (discipline >= 40) return 1.3;
        if (discipline >= 20) return 1.0;
        return 0.8;
    }
}
