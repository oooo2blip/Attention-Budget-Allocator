package com.attention.allocator.repository;

import com.attention.allocator.entity.DailyEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnvironmentRepository extends JpaRepository<DailyEnvironment, Long> {

    Optional<DailyEnvironment> findByDate(LocalDate date);

    List<DailyEnvironment> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    boolean existsByDate(LocalDate date);
}
