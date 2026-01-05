package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Project;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for creating a new project.
 */
public interface CreateProjectUseCase {

    /**
     * Command for creating a project.
     */
    record CreateProjectCommand(
            String name,
            String description,
            UUID ownerId,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        public CreateProjectCommand {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Project name cannot be null or empty");
            }
            if (ownerId == null) {
                throw new IllegalArgumentException("Owner ID cannot be null");
            }
        }
    }

    /**
     * Creates a new project.
     *
     * @param command the create project command
     * @return the created project
     */
    Project create(CreateProjectCommand command);
}
