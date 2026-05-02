package com.attention.allocator.repository;

import com.attention.allocator.entity.StateHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StateHistoryRepository extends JpaRepository<StateHistory, Long> {

    Optional<StateHistory> findByDate(LocalDate date);

    List<StateHistory> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    List<StateHistory> findAllByOrderByDateDesc();

    @Query("SELECT s FROM StateHistory s WHERE s.date <= :endDate ORDER BY s.date DESC LIMIT :limit")
    List<StateHistory> findRecentHistory(LocalDate endDate, int limit);

    @Query("SELECT s FROM StateHistory s WHERE s.date < :date ORDER BY s.date DESC LIMIT 1")
    Optional<StateHistory> findPreviousHistory(LocalDate date);
}
