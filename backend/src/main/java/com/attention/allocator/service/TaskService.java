package com.attention.allocator.service;

import com.attention.allocator.dto.CreateTaskDTO;
import com.attention.allocator.entity.Task;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    @Transactional
    public Task createTask(CreateTaskDTO dto) {
        Task task = new Task();
        task.setName(dto.getName());
        task.setCost(dto.getCost());
        task.setType(dto.getType());
        task.setRewardType(dto.getRewardType());
        
        if (dto.getWeight() != null) {
            task.setWeight(dto.getWeight());
        }
        
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Task> getTasksByType(TaskType type) {
        return taskRepository.findByType(type);
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Task updateTask(Long id, CreateTaskDTO dto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("任务不存在: " + id));
        
        task.setName(dto.getName());
        task.setCost(dto.getCost());
        task.setType(dto.getType());
        task.setRewardType(dto.getRewardType());
        
        if (dto.getWeight() != null) {
            task.setWeight(dto.getWeight());
        }
        
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}
