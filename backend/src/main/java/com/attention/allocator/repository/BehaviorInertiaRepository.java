package com.attention.allocator.repository;

import com.attention.allocator.entity.BehaviorInertia;
import com.attention.allocator.enums.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BehaviorInertiaRepository extends JpaRepository<BehaviorInertia, Long> {

    Optional<BehaviorInertia> findByTaskType(TaskType taskType);

    List<BehaviorInertia> findAllByOrderByWeightDesc();

    List<BehaviorInertia> findByConsecutiveDaysGreaterThanEqual(int days);

    boolean existsByTaskType(TaskType taskType);
}
