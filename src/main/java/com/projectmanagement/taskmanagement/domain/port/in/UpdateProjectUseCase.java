package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Project;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for updating projects.
 */
public interface UpdateProjectUseCase {

    /**
     * Command for updating a project.
     */
    record UpdateProjectCommand(
            UUID projectId,
            String name,
            String description,
            LocalDateTime startDate,
            LocalDateTime endDate) {
    }

    /**
     * Updates a project.
     *
     * @param command the update command
     * @return the updated project
     */
    Project execute(UpdateProjectCommand command);
}
