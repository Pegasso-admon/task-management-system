package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.TaskNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.in.GetTaskUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for retrieving tasks.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetTaskService implements GetTaskUseCase {

    private final TaskRepositoryPort taskRepositoryPort;

    @Override
    public Task getById(UUID taskId) {
        return taskRepositoryPort.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with ID: " + taskId));
    }

    @Override
    public List<Task> getByProjectId(UUID projectId) {
        return taskRepositoryPort.findByProjectId(projectId);
    }

    @Override
    public List<Task> getByAssignedUser(UUID userId) {
        return taskRepositoryPort.findByAssignedTo(userId);
    }

    @Override
    public List<Task> getAll() {
        return taskRepositoryPort.findAll();
    }

    @Override
    public com.projectmanagement.taskmanagement.domain.model.Page<Task> getAll(int page, int size) {
        return taskRepositoryPort.findAll(page, size);
    }
}
