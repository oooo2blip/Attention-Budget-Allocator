package com.attention.allocator.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "state_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateHistory {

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

    private Double energyDelta;

    private Double focusDelta;

    private Double burnoutDelta;

    private Double disciplineDelta;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (energyDelta == null) energyDelta = 0.0;
        if (focusDelta == null) focusDelta = 0.0;
        if (burnoutDelta == null) burnoutDelta = 0.0;
        if (disciplineDelta == null) disciplineDelta = 0.0;
    }
}
