package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.mapper;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.ActivateProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.in.CreateProjectUseCase;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.CreateProjectRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.ProjectResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProjectWebMapper {

    public CreateProjectUseCase.CreateProjectCommand toCommand(CreateProjectRequest request) {
        return new CreateProjectUseCase.CreateProjectCommand(
                request.name(),
                request.description(),
                request.ownerId(),
                request.startDate(),
                request.endDate());
    }

    public ActivateProjectUseCase.ActivateProjectCommand toActivateCommand(UUID projectId, UUID userId) {
        return new ActivateProjectUseCase.ActivateProjectCommand(
                projectId,
                userId);
    }

    public ProjectResponse toResponse(Project project) {
        return ProjectResponse.builder()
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
}
