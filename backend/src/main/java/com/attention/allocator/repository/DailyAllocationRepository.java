package com.attention.allocator.repository;

import com.attention.allocator.entity.DailyAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyAllocationRepository extends JpaRepository<DailyAllocation, Long> {

    List<DailyAllocation> findByDateOrderByCreatedAtDesc(LocalDate date);

    @Query("SELECT SUM(a.allocatedAmount) FROM DailyAllocation a WHERE a.date = :date")
    Integer sumAllocatedAmountByDate(LocalDate date);

    void deleteByDate(LocalDate date);

    boolean existsByDate(LocalDate date);
}
