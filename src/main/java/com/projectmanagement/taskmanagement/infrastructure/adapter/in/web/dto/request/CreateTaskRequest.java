package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request;

import com.projectmanagement.taskmanagement.domain.model.Task;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTaskRequest(
                @NotBlank(message = "Task title is required") String title,

                String description,

                Task.TaskPriority priority,

                @NotNull(message = "Project ID is required") UUID projectId,

                UUID assignedTo,

                LocalDateTime dueDate) {
}
