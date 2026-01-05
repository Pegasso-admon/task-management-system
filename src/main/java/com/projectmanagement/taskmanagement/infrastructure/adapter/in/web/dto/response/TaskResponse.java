package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response;

import com.projectmanagement.taskmanagement.domain.model.Task;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record TaskResponse(
        UUID id,
        String title,
        String description,
        Task.TaskStatus status,
        Task.TaskPriority priority,
        UUID projectId,
        UUID assignedTo,
        LocalDateTime dueDate,
        LocalDateTime completedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
