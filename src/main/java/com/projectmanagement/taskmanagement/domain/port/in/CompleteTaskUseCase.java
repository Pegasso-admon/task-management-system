package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Task;

import java.util.UUID;

/**
 * Use case for completing a task.
 */
public interface CompleteTaskUseCase {

    /**
     * Completes a task.
     *
     * @param taskId the task ID
     * @return the completed task
     */
    Task execute(UUID taskId);

    record CompleteTaskCommand(
            UUID taskId,
            UUID completedBy) {
        public CompleteTaskCommand {
            if (taskId == null) {
                throw new IllegalArgumentException("Task ID cannot be null");
            }
            if (completedBy == null) {
                throw new IllegalArgumentException("Completed by user ID cannot be null");
            }
        }
    }
}
