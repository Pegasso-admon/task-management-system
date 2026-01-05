package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.exception.TaskNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.CompleteTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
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
public class CompleteTaskService implements CompleteTaskUseCase {

        private final TaskRepositoryPort taskRepositoryPort;
        private final ProjectRepositoryPort projectRepositoryPort;
        private final AuditLogPort auditLogPort;
        private final CurrentUserPort currentUserPort;
        private final com.projectmanagement.taskmanagement.domain.port.out.NotificationPort notificationPort;

        @Override
        public Task execute(UUID taskId) {
                Task task = taskRepositoryPort.findById(taskId)
                                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + taskId));

                // Verify project exists
                Project project = projectRepositoryPort.findById(task.getProjectId())
                                .orElseThrow(() -> new ProjectNotFoundException(
                                                "Project not found with ID: " + task.getProjectId()));

                // Complete the task
                task.complete();

                Task completedTask = taskRepositoryPort.save(task);

                // Audit log
                auditLogPort.logTaskCompleted(
                                completedTask.getId(),
                                currentUserPort.getCurrentUserId(),
                                LocalDateTime.now());

                // Notification (Rule 6)
                notificationPort.notifyTaskCompleted(completedTask.getId(), project.getOwnerId());

                return completedTask;
        }
}
