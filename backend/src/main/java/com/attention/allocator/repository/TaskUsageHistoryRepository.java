package com.attention.allocator.repository;

import com.attention.allocator.entity.TaskUsageHistory;
import com.attention.allocator.enums.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskUsageHistoryRepository extends JpaRepository<TaskUsageHistory, Long> {

    Optional<TaskUsageHistory> findByTaskTypeAndDate(TaskType taskType, LocalDate date);

    Optional<TaskUsageHistory> findByTaskIdAndDate(Long taskId, LocalDate date);

    List<TaskUsageHistory> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    List<TaskUsageHistory> findByTaskTypeOrderByDateDesc(TaskType taskType);

    List<TaskUsageHistory> findByTaskIdOrderByDateDesc(Long taskId);

    @Query("SELECT h FROM TaskUsageHistory h WHERE h.taskType = :taskType AND h.date < :date ORDER BY h.date DESC")
    List<TaskUsageHistory> findRecentByTaskTypeBeforeDate(@Param("taskType") TaskType taskType, @Param("date") LocalDate date);

    @Query("SELECT h FROM TaskUsageHistory h WHERE h.taskId = :taskId AND h.date < :date ORDER BY h.date DESC")
    List<TaskUsageHistory> findRecentByTaskIdBeforeDate(@Param("taskId") Long taskId, @Param("date") LocalDate date);

    @Query("SELECT MAX(h.consecutiveDays) FROM TaskUsageHistory h WHERE h.taskType = :taskType")
    Integer findMaxConsecutiveDaysByTaskType(@Param("taskType") TaskType taskType);

    @Query("SELECT MAX(h.date) FROM TaskUsageHistory h WHERE h.taskType = :taskType")
    LocalDate findLastUsedDateByTaskType(@Param("taskType") TaskType taskType);

    @Query("SELECT MAX(h.date) FROM TaskUsageHistory h WHERE h.taskId = :taskId")
    LocalDate findLastUsedDateByTaskId(@Param("taskId") Long taskId);

    boolean existsByTaskTypeAndDate(TaskType taskType, LocalDate date);
}
