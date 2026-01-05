package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.repository;

import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA repository for Project entities.
 */
@Repository
public interface ProjectJpaRepository extends JpaRepository<ProjectEntity, UUID> {

    List<ProjectEntity> findByOwnerId(UUID ownerId);
}
