package com.attention.allocator.controller;

import com.attention.allocator.dto.ApiResponse;
import com.attention.allocator.dto.CreateTaskDTO;
import com.attention.allocator.entity.Task;
import com.attention.allocator.enums.TaskType;
import com.attention.allocator.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ApiResponse<List<Task>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        return ApiResponse.success(tasks);
    }

    @GetMapping("/type/{type}")
    public ApiResponse<List<Task>> getTasksByType(@PathVariable TaskType type) {
        List<Task> tasks = taskService.getTasksByType(type);
        return ApiResponse.success(tasks);
    }

    @GetMapping("/{id}")
    public ApiResponse<Task> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id)
                .map(task -> ApiResponse.success(task))
                .orElse(ApiResponse.error("任务不存在"));
    }

    @PostMapping
    public ApiResponse<Task> createTask(@Valid @RequestBody CreateTaskDTO dto) {
        Task task = taskService.createTask(dto);
        return ApiResponse.success("任务创建成功", task);
    }

    @PutMapping("/{id}")
    public ApiResponse<Task> updateTask(@PathVariable Long id, 
                                         @Valid @RequestBody CreateTaskDTO dto) {
        try {
            Task task = taskService.updateTask(id, dto);
            return ApiResponse.success("任务更新成功", task);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ApiResponse.success("任务已删除", null);
    }
}
