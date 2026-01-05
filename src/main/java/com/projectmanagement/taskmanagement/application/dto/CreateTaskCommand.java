package com.projectmanagement.taskmanagement.application.dto;

import com.projectmanagement.taskmanagement.domain.model.Task;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CreateTaskCommand(
        String title,
        String description,
        UUID projectId,
        UUID assignedTo,
        Task.TaskPriority priority,
        LocalDateTime dueDate,
        UUID createdBy) {
    public CreateTaskCommand {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        if (projectId == null) {
            throw new IllegalArgumentException("Project ID cannot be null");
        }
        if (createdBy == null) {
            throw new IllegalArgumentException("Created by user ID cannot be null");
        }
    }
}
