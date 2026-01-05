package com.projectmanagement.taskmanagement.domain.port.in;

import java.util.UUID;

/**
 * Use case for deleting tasks.
 */
public interface DeleteTaskUseCase {

    /**
     * Deletes a task.
     *
     * @param taskId the task ID
     */
    void execute(UUID taskId);
}
