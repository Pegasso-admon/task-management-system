package com.projectmanagement.taskmanagement.domain.model;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import com.projectmanagement.taskmanagement.domain.exception.TaskAlreadyCompletedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Task domain model.
 * Tests business rules and state transitions.
 */
@DisplayName("Task Domain Model Tests")
class TaskTest {

    @Test
    @DisplayName("Should create task with valid data")
    void shouldCreateTaskWithValidData() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        Task task = Task.builder()
                .id(taskId)
                .title("Implement authentication")
                .description("Add JWT authentication to the API")
                .status(Task.TaskStatus.TODO)
                .priority(Task.TaskPriority.HIGH)
                .projectId(projectId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertNotNull(task);
        assertEquals(taskId, task.getId());
        assertEquals("Implement authentication", task.getTitle());
        assertEquals(Task.TaskStatus.TODO, task.getStatus());
        assertEquals(Task.TaskPriority.HIGH, task.getPriority());
    }

    @Test
    @DisplayName("Should complete task successfully")
    void shouldCompleteTaskSuccessfully() {
        Task task = Task.builder()
                .id(UUID.randomUUID())
                .title("Test task")
                .status(Task.TaskStatus.IN_PROGRESS)
                .priority(Task.TaskPriority.MEDIUM)
                .projectId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        task.complete();

        assertEquals(Task.TaskStatus.COMPLETED, task.getStatus());
        assertNotNull(task.getCompletedAt());
    }

    @Test
    @DisplayName("Should throw exception when completing already completed task")
    void shouldThrowExceptionWhenCompletingAlreadyCompletedTask() {
        Task task = Task.builder()
                .id(UUID.randomUUID())
                .title("Test task")
                .status(Task.TaskStatus.COMPLETED)
                .priority(Task.TaskPriority.MEDIUM)
                .projectId(UUID.randomUUID())
                .completedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertThrows(TaskAlreadyCompletedException.class, task::complete);
    }

    @Test
    @DisplayName("Should assign task to user")
    void shouldAssignTaskToUser() {
        UUID userId = UUID.randomUUID();
        Task task = Task.builder()
                .id(UUID.randomUUID())
                .title("Test task")
                .status(Task.TaskStatus.TODO)
                .priority(Task.TaskPriority.MEDIUM)
                .projectId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        task.assignTo(userId);

        assertEquals(userId, task.getAssignedTo());
    }

    @Test
    @DisplayName("Should detect overdue task")
    void shouldDetectOverdueTask() {
        Task task = Task.builder()
                .id(UUID.randomUUID())
                .title("Overdue task")
                .status(Task.TaskStatus.TODO)
                .priority(Task.TaskPriority.HIGH)
                .projectId(UUID.randomUUID())
                .dueDate(LocalDateTime.now().minusDays(1))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertTrue(task.isOverdue());
    }

    @Test
    @DisplayName("Should not be overdue when no due date")
    void shouldNotBeOverdueWhenNoDueDate() {
        Task task = Task.builder()
                .id(UUID.randomUUID())
                .title("Task without due date")
                .status(Task.TaskStatus.TODO)
                .priority(Task.TaskPriority.MEDIUM)
                .projectId(UUID.randomUUID())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        assertFalse(task.isOverdue());
    }
}
