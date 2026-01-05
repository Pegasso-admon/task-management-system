package com.projectmanagement.taskmanagement.application.dto;

import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID id,
        String name,
        String description,
        ProjectStatus status,
        UUID ownerId,
        LocalDateTime startDate,
        LocalDateTime endDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        int totalTasks,
        int completedTasks) {
}
