package com.projectmanagement.taskmanagement.domain.model;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Project domain model.
 * Tests business rules and state transitions.
 */
@DisplayName("Project Domain Model Tests")
class ProjectTest {

    @Test
    @DisplayName("Should create project with valid data")
    void shouldCreateProjectWithValidData() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();

        Project project = Project.builder()
                .id(projectId)
                .name("E-Commerce Platform")
                .description("Build modern e-commerce platform")
                .status(ProjectStatus.DRAFT)
                .ownerId(ownerId)
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusMonths(6))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertNotNull(project);
        assertEquals(projectId, project.getId());
        assertEquals("E-Commerce Platform", project.getName());
        assertEquals(ProjectStatus.DRAFT, project.getStatus());
        assertEquals(ownerId, project.getOwnerId());
    }

    @Test
    @DisplayName("Should activate project successfully")
    void shouldActivateProjectSuccessfully() {
        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name("Test Project")
                .status(ProjectStatus.DRAFT)
                .ownerId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        project.activate();

        assertEquals(ProjectStatus.ACTIVE, project.getStatus());
    }

    @Test
    @DisplayName("Should complete project successfully")
    void shouldCompleteProjectSuccessfully() {
        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name("Test Project")
                .status(ProjectStatus.ACTIVE)
                .ownerId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        project.complete();

        assertEquals(ProjectStatus.COMPLETED, project.getStatus());
    }

    @Test
    @DisplayName("Should throw exception when activating already active project")
    void shouldThrowExceptionWhenActivatingAlreadyActiveProject() {
        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name("Test Project")
                .status(ProjectStatus.ACTIVE)
                .ownerId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertThrows(BusinessRuleViolationException.class, project::activate);
    }

    @Test
    @DisplayName("Should verify project ownership")
    void shouldVerifyProjectOwnership() {
        UUID ownerId = UUID.randomUUID();
        Project project = Project.builder()
                .id(UUID.randomUUID())
                .name("Test Project")
                .status(ProjectStatus.DRAFT)
                .ownerId(ownerId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertTrue(project.isOwnedBy(ownerId));
        assertFalse(project.isOwnedBy(UUID.randomUUID()));
    }
}
