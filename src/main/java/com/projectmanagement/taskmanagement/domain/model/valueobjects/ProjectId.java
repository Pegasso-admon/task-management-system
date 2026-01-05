package com.projectmanagement.taskmanagement.domain.model.valueobjects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@Getter
@EqualsAndHashCode
public class ProjectId {
    private final UUID value;

    public ProjectId(UUID value) {
        if (value == null) {
            throw new IllegalArgumentException("ProjectId cannot be null");
        }
        this.value = value;
    }

    public ProjectId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ProjectId cannot be null or empty");
        }
        try {
            this.value = UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid ProjectId format: " + value, e);
        }
    }

    public static ProjectId generate() {
        return new ProjectId(UUID.randomUUID());
    }

    public static ProjectId of(UUID value) {
        return new ProjectId(value);
    }

    public static ProjectId of(String value) {
        return new ProjectId(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
