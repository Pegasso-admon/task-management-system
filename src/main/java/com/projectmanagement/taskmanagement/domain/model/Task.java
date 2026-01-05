package com.projectmanagement.taskmanagement.domain.model;

import com.projectmanagement.taskmanagement.domain.exception.TaskAlreadyCompletedException;
import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private UUID projectId;
    private UUID assignedTo;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void complete() {
        if (this.status == TaskStatus.COMPLETED) {
            throw new TaskAlreadyCompletedException("Task is already completed");
        }
        this.status = TaskStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void assignTo(UUID userId) {
        if (this.status == TaskStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Cannot reassign completed task");
        }
        this.assignedTo = userId;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePriority(TaskPriority newPriority) {
        this.priority = newPriority;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateStatus(TaskStatus newStatus) {
        if (this.status == TaskStatus.COMPLETED && newStatus != TaskStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Cannot reopen completed task");
        }
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOverdue() {
        return this.dueDate != null &&
                LocalDateTime.now().isAfter(this.dueDate) &&
                this.status != TaskStatus.COMPLETED;
    }

    public boolean isAssignedTo(UUID userId) {
        return this.assignedTo != null && this.assignedTo.equals(userId);
    }

    public enum TaskStatus {
        TODO, IN_PROGRESS, COMPLETED, CANCELLED
    }

    public enum TaskPriority {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}
