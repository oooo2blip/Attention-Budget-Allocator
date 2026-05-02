package com.attention.allocator.repository;

import com.attention.allocator.entity.UserState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserStateRepository extends JpaRepository<UserState, Long> {

    Optional<UserState> findByDate(LocalDate date);

    List<UserState> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);

    List<UserState> findAllByOrderByDateDesc();

    @Query("SELECT u FROM UserState u WHERE u.date <= :endDate ORDER BY u.date DESC LIMIT :limit")
    List<UserState> findRecentStates(LocalDate endDate, int limit);

    boolean existsByDate(LocalDate date);

    @Query("SELECT u FROM UserState u WHERE u.date < :date ORDER BY u.date DESC LIMIT 1")
    Optional<UserState> findPreviousState(LocalDate date);
}
