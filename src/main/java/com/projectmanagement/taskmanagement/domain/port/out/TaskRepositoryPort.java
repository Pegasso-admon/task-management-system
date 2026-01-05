package com.projectmanagement.taskmanagement.domain.port.out;

import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepositoryPort {
    Task save(Task task);

    Optional<Task> findById(UUID id);

    List<Task> findByProjectId(UUID projectId);

    // Pagination support can be added if needed, for now returning list
    org.springframework.data.domain.Page<Task> findByProjectId(UUID projectId,
            org.springframework.data.domain.Pageable pageable);

    void deleteById(UUID id);

    List<Task> findByAssignedTo(UUID userId);

    List<Task> findAll();

    com.projectmanagement.taskmanagement.domain.model.Page<Task> findAll(int page, int size);

    boolean existsById(UUID id);

    long countByProjectIdAndStatus(UUID projectId, TaskStatus status);
}
