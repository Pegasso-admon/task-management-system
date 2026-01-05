package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CreateProjectRequest(
        @NotBlank(message = "Project name is required") String name,

        String description,

        @NotNull(message = "Owner ID is required") UUID ownerId,

        LocalDateTime startDate,

        LocalDateTime endDate) {
}
