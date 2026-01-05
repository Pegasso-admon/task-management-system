package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request;

import com.projectmanagement.taskmanagement.domain.model.Task;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record UpdateTaskRequest(
        @NotBlank(message = "Task title is required") String title,

        String description,

        Task.TaskStatus status,

        Task.TaskPriority priority,

        LocalDateTime dueDate) {
}
