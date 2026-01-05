package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.CreateTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.NotificationPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateTaskService implements CreateTaskUseCase {

        private final TaskRepositoryPort taskRepositoryPort;
        private final ProjectRepositoryPort projectRepositoryPort;
        private final AuditLogPort auditLogPort;
        private final NotificationPort notificationPort;
        private final CurrentUserPort currentUserPort;

        @Override
        public Task create(CreateTaskUseCase.CreateTaskCommand command) {
                // Verify project exists
                Project project = projectRepositoryPort.findById(command.projectId())
                                .orElseThrow(() -> new ProjectNotFoundException(
                                                "Project not found with ID: " + command.projectId()));

                Task task = Task.builder()
                                .id(UUID.randomUUID())
                                .title(command.title())
                                .description(command.description())
                                .status(command.status())
                                .priority(command.priority())
                                .projectId(command.projectId())
                                .assignedTo(command.assignedTo())
                                .dueDate(command.dueDate())
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                Task savedTask = taskRepositoryPort.save(task);

                // Audit log
                auditLogPort.logTaskCreated(
                                savedTask.getId(),
                                savedTask.getProjectId(),
                                currentUserPort.getCurrentUserId(),
                                LocalDateTime.now());

                // Notification if assigned
                if (savedTask.getAssignedTo() != null) {
                        notificationPort.notifyTaskAssigned(
                                        savedTask.getId(),
                                        savedTask.getAssignedTo());
                }

                return savedTask;
        }
}
