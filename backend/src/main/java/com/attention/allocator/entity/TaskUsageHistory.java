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
@Table(name = "task_usage_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskUsageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType taskType;

    @Column(nullable = false)
    private Long taskId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Integer allocatedAmount;

    @Column(nullable = false)
    private Integer consecutiveDays;

    @Column(nullable = false)
    private Integer daysSinceLastUse;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (consecutiveDays == null) consecutiveDays = 0;
        if (daysSinceLastUse == null) daysSinceLastUse = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
