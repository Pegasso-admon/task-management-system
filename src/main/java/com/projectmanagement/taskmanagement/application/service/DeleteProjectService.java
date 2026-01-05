package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.exception.UnauthorizedAccessException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.DeleteProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for deleting projects.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DeleteProjectService implements DeleteProjectUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;

    @Override
    public void execute(UUID projectId) {
        Project project = projectRepositoryPort.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with ID: " + projectId));

        if (!project.isOwnedBy(currentUserPort.getCurrentUserId())) {
            throw new UnauthorizedAccessException("User is not authorized to delete this project");
        }

        projectRepositoryPort.deleteById(projectId);

        auditLogPort.log("PROJECT_DELETED", "Project deleted: " + project.getName(), projectId);
    }
}
