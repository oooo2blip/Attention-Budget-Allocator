package com.attention.allocator.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_results", uniqueConstraints = {
    @UniqueConstraint(columnNames = "date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Integer totalAttention;

    @Column(nullable = false)
    private Integer usedAttention;

    @Column(nullable = false)
    private Boolean isOverdraft;

    @Column(nullable = false)
    private Double happinessValue;

    @Column(nullable = false)
    private Double growthValue;

    @Column(nullable = false)
    private Double wasteRate;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
