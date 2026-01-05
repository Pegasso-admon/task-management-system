package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Task;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for updating tasks.
 */
public interface UpdateTaskUseCase {

    /**
     * Command for updating a task.
     */
    record UpdateTaskCommand(
            UUID taskId,
            String title,
            String description,
            Task.TaskStatus status,
            Task.TaskPriority priority,
            LocalDateTime dueDate) {
    }

    /**
     * Updates a task.
     *
     * @param command the update command
     * @return the updated task
     */
    Task execute(UpdateTaskCommand command);
}
