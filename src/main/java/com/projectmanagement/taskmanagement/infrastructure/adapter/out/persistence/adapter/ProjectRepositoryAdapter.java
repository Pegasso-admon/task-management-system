package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.adapter;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.mapper.ProjectPersistenceMapper;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.repository.ProjectJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Adapter implementation for Project repository port.
 */
@Component
@RequiredArgsConstructor
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final ProjectJpaRepository projectJpaRepository;
    private final ProjectPersistenceMapper projectPersistenceMapper;

    @Override
    public Project save(Project project) {
        if (project.getId() != null) {
            Optional<ProjectEntity> existingOpt = projectJpaRepository.findById(project.getId());
            if (existingOpt.isPresent()) {
                ProjectEntity existing = existingOpt.get();
                existing.setName(project.getName());
                existing.setDescription(project.getDescription());
                existing.setStatus(project.getStatus());
                existing.setOwnerId(project.getOwnerId());
                existing.setStartDate(project.getStartDate());
                existing.setEndDate(project.getEndDate());
                // Do not touch tasks list to prevent orphanRemoval
                ProjectEntity savedEntity = projectJpaRepository.save(existing);
                return projectPersistenceMapper.toDomain(savedEntity);
            }
        }

        ProjectEntity entity = projectPersistenceMapper.toEntity(project);
        ProjectEntity savedEntity = projectJpaRepository.save(entity);
        return projectPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return projectJpaRepository.findById(id)
                .map(projectPersistenceMapper::toDomain);
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return projectJpaRepository.findByOwnerId(ownerId).stream()
                .map(projectPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Project> findAll() {
        return projectJpaRepository.findAll().stream()
                .map(projectPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        projectJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return projectJpaRepository.existsById(id);
    }
}
