package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.GetProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for retrieving projects.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetProjectService implements GetProjectUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;

    @Override
    public Project getById(UUID projectId) {
        return projectRepositoryPort.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with ID: " + projectId));
    }

    @Override
    public List<Project> getByOwnerId(UUID ownerId) {
        return projectRepositoryPort.findByOwnerId(ownerId);
    }

    @Override
    public List<Project> getAll() {
        return projectRepositoryPort.findAll();
    }
}
