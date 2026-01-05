package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.exception.UnauthorizedAccessException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.UpdateProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for updating projects.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UpdateProjectService implements UpdateProjectUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;
    private final CurrentUserPort currentUserPort;
    private final AuditLogPort auditLogPort;

    @Override
    public Project execute(UpdateProjectCommand command) {
        Project project = projectRepositoryPort.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with ID: " + command.projectId()));

        if (!project.isOwnedBy(currentUserPort.getCurrentUserId())) {
            throw new UnauthorizedAccessException("User is not authorized to update this project");
        }

        Project updatedProject = Project.builder()
                .id(project.getId())
                .name(command.name() != null ? command.name() : project.getName())
                .description(command.description() != null ? command.description() : project.getDescription())
                .status(project.getStatus())
                .ownerId(project.getOwnerId())
                .startDate(command.startDate() != null ? command.startDate() : project.getStartDate())
                .endDate(command.endDate() != null ? command.endDate() : project.getEndDate())
                .createdAt(project.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Project saved = projectRepositoryPort.save(updatedProject);

        auditLogPort.log("PROJECT_UPDATED", "Project updated: " + saved.getName(), saved.getId());

        return saved;
    }
}
