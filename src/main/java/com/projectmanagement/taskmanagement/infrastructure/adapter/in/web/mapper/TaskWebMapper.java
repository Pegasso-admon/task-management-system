package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.mapper;

import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.CompleteTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.in.CreateTaskUseCase;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.CreateTaskRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.TaskResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TaskWebMapper {

    public CreateTaskUseCase.CreateTaskCommand toCommand(CreateTaskRequest request) {
        return new CreateTaskUseCase.CreateTaskCommand(
                request.title(),
                request.description(),
                Task.TaskStatus.TODO, // Default status
                request.priority(),
                request.projectId(),
                request.assignedTo(),
                request.dueDate());
    }

    public CompleteTaskUseCase.CompleteTaskCommand toCompleteCommand(UUID taskId, UUID userId) {
        return new CompleteTaskUseCase.CompleteTaskCommand(taskId, userId);
    }

    public TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .projectId(task.getProjectId())
                .assignedTo(task.getAssignedTo())
                .dueDate(task.getDueDate())
                .completedAt(task.getCompletedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
