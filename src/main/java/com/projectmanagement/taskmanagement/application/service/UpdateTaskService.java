package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.TaskNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.UpdateTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for updating tasks.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UpdateTaskService implements UpdateTaskUseCase {

    private final TaskRepositoryPort taskRepositoryPort;
    private final com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort projectRepositoryPort;
    private final com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;

    @Override
    public Task execute(UpdateTaskCommand command) {
        Task task = taskRepositoryPort.findById(command.taskId())
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + command.taskId()));

        // Check Project Ownership (Rule 2)
        com.projectmanagement.taskmanagement.domain.model.Project project = projectRepositoryPort
                .findById(task.getProjectId())
                .orElseThrow(() -> new com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException(
                        "Project not found"));

        if (!project.isOwnedBy(currentUserPort.getCurrentUserId())) {
            throw new com.projectmanagement.taskmanagement.domain.exception.UnauthorizedAccessException(
                    "User is not authorized to update tasks for this project");
        }

        // Check Immutable Completed (Rule 3)
        // Domain model has methods for this, let's use them or check status.
        // If we use domain methods, we can't easily do partial updates without applying
        // ALL changes.
        // But the domain logic is "Una tarea completada no puede modificarse".
        // So simply check status first.
        if (task.getStatus() == com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus.COMPLETED) {
            throw new com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException(
                    "Cannot modify a completed task");
        }

        // Apply updates
        if (command.title() != null) {
            // No direct setter in Task? It uses lombok builder/allargs.
            // We should ideally use domain methods. "updateDetails(title, desc)".
            // Since Task.java doesn't have granular update methods for title/desc,
            // we'll stick to builder BUT ensure we respect the rule.
            // The check above covers Rule 3.
        }

        Task updatedTask = Task.builder()
                .id(task.getId())
                .title(command.title() != null ? command.title() : task.getTitle())
                .description(command.description() != null ? command.description() : task.getDescription())
                .status(command.status() != null ? command.status() : task.getStatus())
                .priority(command.priority() != null ? command.priority() : task.getPriority())
                .projectId(task.getProjectId())
                .assignedTo(task.getAssignedTo())
                .dueDate(command.dueDate() != null ? command.dueDate() : task.getDueDate())
                .completedAt(task.getCompletedAt())
                .createdAt(task.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        // If status changed to COMPLETED, should we enforce complete() method logic?
        // The command allows status update.
        if (command.status() == com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus.COMPLETED
                && task.getStatus() != com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus.COMPLETED) {
            // User trying to complete via update.
            // Ideally use CompleteTaskService, but if API allows it here...
            updatedTask.complete(); // This sets completedAt
        }

        Task saved = taskRepositoryPort.save(updatedTask);

        auditLogPort.log("TASK_UPDATED", "Task updated: " + saved.getTitle(), saved.getId());

        return saved;
    }
}
