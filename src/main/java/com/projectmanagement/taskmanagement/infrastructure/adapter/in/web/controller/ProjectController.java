package com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.controller;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import com.projectmanagement.taskmanagement.domain.port.in.*;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.CreateProjectRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.request.UpdateProjectRequest;
import com.projectmanagement.taskmanagement.infrastructure.adapter.in.web.dto.response.ProjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for project operations.
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management endpoints")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final com.projectmanagement.taskmanagement.domain.port.in.RevertProjectToDraftUseCase revertProjectToDraftUseCase;
    private final GetProjectUseCase getProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;

    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody CreateProjectRequest request) {
        CreateProjectUseCase.CreateProjectCommand command = new CreateProjectUseCase.CreateProjectCommand(
                request.name(),
                request.description(),
                request.ownerId(),
                request.startDate(),
                request.endDate());

        Project project = createProjectUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(project));
    }

    @GetMapping
    @Operation(summary = "Get all projects")
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        List<Project> projects = getProjectUseCase.getAll();
        List<ProjectResponse> responses = projects.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable UUID id) {
        Project project = getProjectUseCase.getById(id);
        return ResponseEntity.ok(toResponse(project));
    }

    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Get projects by owner")
    public ResponseEntity<List<ProjectResponse>> getProjectsByOwner(@PathVariable UUID ownerId) {
        List<Project> projects = getProjectUseCase.getByOwnerId(ownerId);
        List<ProjectResponse> responses = projects.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a project")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {
        UpdateProjectUseCase.UpdateProjectCommand command = new UpdateProjectUseCase.UpdateProjectCommand(
                id,
                request.name(),
                request.description(),
                request.startDate(),
                request.endDate());

        Project project = updateProjectUseCase.execute(command);
        return ResponseEntity.ok(toResponse(project));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a project")
    public ResponseEntity<Void> deleteProject(@PathVariable UUID id) {
        deleteProjectUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate a project")
    public ResponseEntity<ProjectResponse> activateProject(@PathVariable UUID id) {
        ActivateProjectUseCase.ActivateProjectCommand command = new ActivateProjectUseCase.ActivateProjectCommand(id,
                null); // userId can be null, will be fetched from CurrentUserPort
        Project project = activateProjectUseCase.activateProject(command);
        return ResponseEntity.ok(toResponse(project));
    }

    @PostMapping("/{id}/draft")
    @Operation(summary = "Revert a project to draft")
    public ResponseEntity<ProjectResponse> revertProjectToDraft(@PathVariable UUID id) {
        com.projectmanagement.taskmanagement.domain.port.in.RevertProjectToDraftUseCase.RevertProjectToDraftCommand command = new com.projectmanagement.taskmanagement.domain.port.in.RevertProjectToDraftUseCase.RevertProjectToDraftCommand(
                id, null);
        Project project = revertProjectToDraftUseCase.revertToDraft(command);
        return ResponseEntity.ok(toResponse(project));
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getOwnerId(),
                project.getStartDate(),
                project.getEndDate(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }
}
