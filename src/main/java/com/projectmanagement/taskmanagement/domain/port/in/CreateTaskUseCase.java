package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Task;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for creating a new task.
 */
public interface CreateTaskUseCase {

    /**
     * Command for creating a task.
     */
    record CreateTaskCommand(
            String title,
            String description,
            Task.TaskStatus status,
            Task.TaskPriority priority,
            UUID projectId,
            UUID assignedTo,
            LocalDateTime dueDate) {
        public CreateTaskCommand {
            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("Task title cannot be null or empty");
            }
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
        }
    }

    /**
     * Creates a new task.
     *
     * @param command the create task command
     * @return the created task
     */
    Task create(CreateTaskCommand command);
}
