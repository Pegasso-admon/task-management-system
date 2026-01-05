package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import com.projectmanagement.taskmanagement.domain.port.in.CreateProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.NotificationPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateProjectService implements CreateProjectUseCase {

        private final ProjectRepositoryPort projectRepository;
        private final AuditLogPort auditLogPort;
        private final CurrentUserPort currentUserPort;

        @Override
        public Project create(CreateProjectUseCase.CreateProjectCommand command) {
                Project project = Project.builder()
                                .id(UUID.randomUUID())
                                .name(command.name())
                                .description(command.description())
                                .status(ProjectStatus.DRAFT)
                                .ownerId(command.ownerId())
                                .startDate(command.startDate())
                                .endDate(command.endDate())
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                Project savedProject = projectRepository.save(project);

                auditLogPort.logProjectCreated(
                                savedProject.getId(),
                                currentUserPort.getCurrentUserId(),
                                LocalDateTime.now());

                return savedProject;
        }
}
