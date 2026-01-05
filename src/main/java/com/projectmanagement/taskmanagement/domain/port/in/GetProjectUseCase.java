package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Project;

import java.util.List;
import java.util.UUID;

/**
 * Use case for retrieving projects.
 */
public interface GetProjectUseCase {

    /**
     * Gets a project by ID.
     *
     * @param projectId the project ID
     * @return the project
     */
    Project getById(UUID projectId);

    /**
     * Gets all projects for a specific owner.
     *
     * @param ownerId the owner ID
     * @return list of projects
     */
    List<Project> getByOwnerId(UUID ownerId);

    /**
     * Gets all projects.
     *
     * @return list of all projects
     */
    List<Project> getAll();
}
