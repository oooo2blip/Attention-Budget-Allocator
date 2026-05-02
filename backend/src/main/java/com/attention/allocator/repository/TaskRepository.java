package com.attention.allocator.repository;

import com.attention.allocator.entity.Task;
import com.attention.allocator.enums.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByType(TaskType type);

    List<Task> findAllByOrderByCreatedAtDesc();
}
