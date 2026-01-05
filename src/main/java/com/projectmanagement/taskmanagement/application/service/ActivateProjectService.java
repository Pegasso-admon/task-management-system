package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.ActivateProjectUseCase;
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
public class ActivateProjectService implements ActivateProjectUseCase {

        private final ProjectRepositoryPort projectRepositoryPort;
        private final com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort taskRepositoryPort;
        private final AuditLogPort auditLogPort;
        private final NotificationPort notificationPort;
        private final CurrentUserPort currentUserPort;

        @Override
        public Project activateProject(ActivateProjectCommand command) {
                Project project = projectRepositoryPort.findById(command.projectId())
                                .orElseThrow(() -> new ProjectNotFoundException(
                                                "Project not found with ID: " + command.projectId()));

                // Business Rule: A project can only be activated if it has at least one active
                // task
                // We check for tasks in TODO or IN_PROGRESS status.

                long activeTasksCount = taskRepositoryPort.countByProjectIdAndStatus(project.getId(),
                                com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus.TODO)
                                + taskRepositoryPort.countByProjectIdAndStatus(project.getId(),
                                                com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus.IN_PROGRESS);

                if (activeTasksCount == 0) {
                        throw new com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException(
                                        "Project cannot be activated without at least one active task (TODO or IN_PROGRESS)");
                }

                project.activate();

                Project activatedProject = projectRepositoryPort.save(project);

                auditLogPort.logProjectActivated(
                                activatedProject.getId(),
                                currentUserPort.getCurrentUserId(),
                                LocalDateTime.now());

                // Notification
                notificationPort.notifyProjectActivated(
                                activatedProject.getId(),
                                activatedProject.getOwnerId());

                return activatedProject;
        }
}
