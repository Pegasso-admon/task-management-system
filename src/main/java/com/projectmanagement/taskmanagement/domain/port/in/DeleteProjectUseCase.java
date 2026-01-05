package com.projectmanagement.taskmanagement.domain.port.in;

import java.util.UUID;

/**
 * Use case for deleting projects.
 */
public interface DeleteProjectUseCase {

    /**
     * Deletes a project.
     *
     * @param projectId the project ID
     */
    void execute(UUID projectId);
}
