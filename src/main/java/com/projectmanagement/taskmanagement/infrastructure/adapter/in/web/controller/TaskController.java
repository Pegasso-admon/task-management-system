package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.controller;

import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.*;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.CreateTaskRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.UpdateTaskRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for task operations.
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final GetTaskUseCase getTaskUseCase;
    private final UpdateTaskUseCase updateTaskUseCase;
    private final DeleteTaskUseCase deleteTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        CreateTaskUseCase.CreateTaskCommand command = new CreateTaskUseCase.CreateTaskCommand(
                request.title(),
                request.description(),
                Task.TaskStatus.TODO,
                request.priority() != null ? request.priority() : Task.TaskPriority.MEDIUM,
                request.projectId(),
                request.assignedTo(),
                request.dueDate());

        Task task = createTaskUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(task));
    }

    @GetMapping
    @Operation(summary = "Get all tasks (paginated)")
    public ResponseEntity<com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.PagedResponse<TaskResponse>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        com.projectmanagement.taskmanagement.domain.model.Page<Task> taskPage = getTaskUseCase.getAll(page, size);

        List<TaskResponse> responses = taskPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.PagedResponse<TaskResponse> response = new com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.PagedResponse<>(
                responses,
                taskPage.getPageNumber(),
                taskPage.getPageSize(),
                taskPage.getTotalElements(),
                taskPage.getTotalPages(),
                taskPage.hasNext(),
                taskPage.hasPrevious());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable UUID id) {
        Task task = getTaskUseCase.getById(id);
        return ResponseEntity.ok(toResponse(task));
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "Get tasks by project")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable UUID projectId) {
        List<Task> tasks = getTaskUseCase.getByProjectId(projectId);
        List<TaskResponse> responses = tasks.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/assigned/{userId}")
    @Operation(summary = "Get tasks assigned to user")
    public ResponseEntity<List<TaskResponse>> getTasksByAssignedUser(@PathVariable UUID userId) {
        List<Task> tasks = getTaskUseCase.getByAssignedUser(userId);
        List<TaskResponse> responses = tasks.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskRequest request) {
        UpdateTaskUseCase.UpdateTaskCommand command = new UpdateTaskUseCase.UpdateTaskCommand(
                id,
                request.title(),
                request.description(),
                request.status(),
                request.priority(),
                request.dueDate());

        Task task = updateTaskUseCase.execute(command);
        return ResponseEntity.ok(toResponse(task));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {
        deleteTaskUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete a task")
    public ResponseEntity<TaskResponse> completeTask(@PathVariable UUID id) {
        Task task = completeTaskUseCase.execute(id);
        return ResponseEntity.ok(toResponse(task));
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                Task.TaskStatus.valueOf(task.getStatus().name()),
                task.getPriority(),
                task.getProjectId(),
                task.getAssignedTo(),
                task.getDueDate(),
                task.getCompletedAt(),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
