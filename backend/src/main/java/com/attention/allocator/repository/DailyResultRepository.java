package com.attention.allocator.repository;

import com.attention.allocator.entity.DailyResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyResultRepository extends JpaRepository<DailyResult, Long> {

    Optional<DailyResult> findByDate(LocalDate date);

    List<DailyResult> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    List<DailyResult> findAllByOrderByDateDesc();

    @Query("SELECT d FROM DailyResult d WHERE d.date <= :endDate ORDER BY d.date DESC LIMIT :limit")
    List<DailyResult> findRecentResults(LocalDate endDate, int limit);

    boolean existsByDate(LocalDate date);
}
