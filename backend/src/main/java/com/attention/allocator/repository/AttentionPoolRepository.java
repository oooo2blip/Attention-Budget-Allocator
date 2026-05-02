package com.attention.allocator.repository;

import com.attention.allocator.entity.AttentionPool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface AttentionPoolRepository extends JpaRepository<AttentionPool, Long> {

    Optional<AttentionPool> findByDate(LocalDate date);

    boolean existsByDate(LocalDate date);
}
