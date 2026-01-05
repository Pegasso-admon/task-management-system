package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.adapter;

import com.projectmanagement.taskmanagement.domain.model.Task;
import com.projectmanagement.taskmanagement.domain.port.out.TaskRepositoryPort;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.TaskEntity;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.mapper.TaskPersistenceMapper;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.repository.TaskJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementation for Task repository port.
 */
@Component
@RequiredArgsConstructor
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final TaskJpaRepository taskJpaRepository;
    private final TaskPersistenceMapper taskPersistenceMapper;

    @Override
    public Task save(Task task) {
        TaskEntity entity = taskPersistenceMapper.toEntity(task);
        TaskEntity savedEntity = taskJpaRepository.save(entity);
        return taskPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return taskJpaRepository.findById(id)
                .map(taskPersistenceMapper::toDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return taskJpaRepository.findByProjectId(projectId).stream()
                .map(taskPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByAssignedTo(UUID userId) {
        return taskJpaRepository.findByAssignedTo(userId).stream()
                .map(taskPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findAll() {
        return taskJpaRepository.findAll().stream()
                .map(taskPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public com.projectmanagement.taskmanagement.domain.model.Page<Task> findAll(int page, int size) {
        org.springframework.data.domain.Page<com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.TaskEntity> taskPage = taskJpaRepository
                .findAll(org.springframework.data.domain.PageRequest.of(page, size));

        List<Task> tasks = taskPage.getContent().stream()
                .map(taskPersistenceMapper::toDomain)
                .collect(Collectors.toList());

        return new com.projectmanagement.taskmanagement.domain.model.Page<>(
                tasks,
                taskPage.getNumber(),
                taskPage.getSize(),
                taskPage.getTotalElements());
    }

    @Override
    public void deleteById(UUID id) {
        taskJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return taskJpaRepository.existsById(id);
    }

    @Override
    public org.springframework.data.domain.Page<Task> findByProjectId(UUID projectId,
            org.springframework.data.domain.Pageable pageable) {
        return taskJpaRepository.findByProjectId(projectId, pageable)
                .map(taskPersistenceMapper::toDomain);
    }

    @Override
    public long countByProjectIdAndStatus(UUID projectId, Task.TaskStatus status) {
        return taskJpaRepository.countByProjectIdAndStatus(projectId, status);
    }
}
