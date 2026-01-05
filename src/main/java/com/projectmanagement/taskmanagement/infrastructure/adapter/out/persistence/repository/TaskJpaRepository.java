package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.repository;

import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for Task entities.
 */
@Repository
public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByProjectId(UUID projectId);

    List<TaskEntity> findByAssignedTo(UUID assignedTo);

    long countByProjectIdAndStatus(UUID projectId,
            com.projectmanagement.taskmanagement.domain.model.Task.TaskStatus status);

    org.springframework.data.domain.Page<TaskEntity> findByProjectId(UUID projectId,
            org.springframework.data.domain.Pageable pageable);
}
