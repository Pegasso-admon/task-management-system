package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.ProjectStatus;
import com.projectmanagement.taskmanagement.domain.port.in.CreateProjectUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CreateProjectService.
 * Tests project creation logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CreateProjectService Tests")
class CreateProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepositoryPort;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private CurrentUserPort currentUserPort;

    @InjectMocks
    private CreateProjectService createProjectService;

    @Test
    @DisplayName("Should create project successfully")
    void shouldCreateProjectSuccessfully() {
        UUID ownerId = UUID.randomUUID();
        CreateProjectUseCase.CreateProjectCommand command = new CreateProjectUseCase.CreateProjectCommand(
                "New Project",
                "Project description",
                ownerId,
                LocalDateTime.now(),
                LocalDateTime.now().plusMonths(6));

        when(projectRepositoryPort.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);

        Project result = createProjectService.create(command);

        assertNotNull(result);
        assertEquals("New Project", result.getName());
        assertEquals("Project description", result.getDescription());
        assertEquals(ProjectStatus.DRAFT, result.getStatus());
        assertEquals(ownerId, result.getOwnerId());

        verify(projectRepositoryPort).save(any(Project.class));
        verify(auditLogPort).logProjectCreated(any(UUID.class), any(UUID.class), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Should create project with minimal data")
    void shouldCreateProjectWithMinimalData() {
        UUID ownerId = UUID.randomUUID();
        CreateProjectUseCase.CreateProjectCommand command = new CreateProjectUseCase.CreateProjectCommand(
                "Minimal Project",
                null,
                ownerId,
                null,
                null);

        when(projectRepositoryPort.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);

        Project result = createProjectService.create(command);

        assertNotNull(result);
        assertEquals("Minimal Project", result.getName());
        assertNull(result.getDescription());
        assertNull(result.getStartDate());
        assertNull(result.getEndDate());

        verify(projectRepositoryPort).save(any(Project.class));
    }
}
