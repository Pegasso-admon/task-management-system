package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.mapper;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Project domain model and ProjectEntity.
 */
@Component
public class ProjectPersistenceMapper {

    public ProjectEntity toEntity(Project project) {
        return ProjectEntity.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .ownerId(project.getOwnerId())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    public Project toDomain(ProjectEntity entity) {
        return Project.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .ownerId(entity.getOwnerId())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
