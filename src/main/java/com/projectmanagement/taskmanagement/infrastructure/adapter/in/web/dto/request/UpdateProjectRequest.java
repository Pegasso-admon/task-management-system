package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record UpdateProjectRequest(
                @NotBlank(message = "Project name is required") String name,

                String description,

                LocalDateTime startDate,

                LocalDateTime endDate) {
}
