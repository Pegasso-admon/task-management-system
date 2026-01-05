package com.projectmanagement.taskmanagement.domain.model;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Project {
    private UUID id;
    private String name;
    private String description;
    private ProjectStatus status;
    private UUID ownerId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private List<Task> tasks = new ArrayList<>();

    public void activate() {
        if (this.status == ProjectStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Project is already active");
        }
        this.status = ProjectStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }

    public void complete() {
        if (this.status == ProjectStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Project is already completed");
        }
        this.status = ProjectStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void archive() {
        this.status = ProjectStatus.ARCHIVED;
        this.updatedAt = LocalDateTime.now();
    }

    public void addTask(Task task) {
        if (this.status == ProjectStatus.ARCHIVED) {
            throw new BusinessRuleViolationException("Cannot add tasks to archived project");
        }
        this.tasks.add(task);
        this.updatedAt = LocalDateTime.now();
    }

    public void revertToDraft() {
        if (this.status != ProjectStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Only active projects can be reverted to draft");
        }
        this.status = ProjectStatus.DRAFT;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isOwnedBy(UUID userId) {
        return this.ownerId.equals(userId);
    }

    public boolean isActive() {
        return this.status == ProjectStatus.ACTIVE;
    }
}
