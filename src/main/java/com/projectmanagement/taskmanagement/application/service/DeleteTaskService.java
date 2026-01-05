package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.TaskNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.DeleteTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for deleting tasks.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DeleteTaskService implements DeleteTaskUseCase {

    private final TaskRepositoryPort taskRepositoryPort;
    private final AuditLogPort auditLogPort;

    @Override
    public void execute(UUID taskId) {
        Task task = taskRepositoryPort.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + taskId));

        taskRepositoryPort.deleteById(taskId);

        auditLogPort.log("TASK_DELETED", "Task deleted: " + task.getTitle(), taskId);
    }
}
