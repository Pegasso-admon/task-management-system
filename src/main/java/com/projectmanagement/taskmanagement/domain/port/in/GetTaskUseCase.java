package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Task;

import java.util.List;
import java.util.UUID;

/**
 * Use case for retrieving tasks.
 */
public interface GetTaskUseCase {

    /**
     * Gets a task by ID.
     *
     * @param taskId the task ID
     * @return the task
     */
    Task getById(UUID taskId);

    /**
     * Gets all tasks for a specific project.
     *
     * @param projectId the project ID
     * @return list of tasks
     */
    List<Task> getByProjectId(UUID projectId);

    /**
     * Gets all tasks assigned to a user.
     *
     * @param userId the user ID
     * @return list of tasks
     */
    List<Task> getByAssignedUser(UUID userId);

    /**
     * Gets all tasks.
     *
     * @return list of all tasks
     */
    List<Task> getAll();

    com.projectmanagement.taskmanagement.domain.model.Page<Task> getAll(int page, int size);
}
