package com.projectmanagement.taskmanagement.application.dto;

import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CreateProjectCommand(
        String name,
        String description,
        UUID ownerId,
        LocalDateTime startDate,
        LocalDateTime endDate) {
    public CreateProjectCommand {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be null or empty");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null");
        }
    }
}
