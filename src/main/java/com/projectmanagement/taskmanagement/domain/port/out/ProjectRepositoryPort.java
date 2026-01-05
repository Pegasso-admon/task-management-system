package com.projectmanagement.taskmanagement.domain.port.out;

import com.projectmanagement.taskmanagement.domain.model.Project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port for project repository operations.
 */
public interface ProjectRepositoryPort {

    /**
     * Saves a project.
     *
     * @param project the project to save
     * @return the saved project
     */
    Project save(Project project);

    /**
     * Finds a project by ID.
     *
     * @param id the project ID
     * @return optional project
     */
    Optional<Project> findById(UUID id);

    /**
     * Finds all projects by owner ID.
     *
     * @param ownerId the owner ID
     * @return list of projects
     */
    List<Project> findByOwnerId(UUID ownerId);

    /**
     * Finds all projects.
     *
     * @return list of all projects
     */
    List<Project> findAll();

    /**
     * Deletes a project by ID.
     *
     * @param id the project ID
     */
    void deleteById(UUID id);

    /**
     * Checks if a project exists.
     *
     * @param id the project ID
     * @return true if exists
     */
    boolean existsById(UUID id);
}
