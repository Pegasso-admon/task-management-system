package com.projectmanagement.taskmanagement.infrastructure.adapter.out.audit;

import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
public class AuditLogAdapter implements AuditLogPort {

    @Override
    public void logProjectCreated(UUID projectId, UUID userId, LocalDateTime timestamp) {
        log.info("AUDIT: Project created - ProjectId: {}, UserId: {}, Timestamp: {}",
                projectId, userId, timestamp);
    }

    @Override
    public void logProjectActivated(UUID projectId, UUID userId, LocalDateTime timestamp) {
        log.info("AUDIT: Project activated - ProjectId: {}, UserId: {}, Timestamp: {}",
                projectId, userId, timestamp);
    }

    @Override
    public void logProjectCompleted(UUID projectId, UUID userId, LocalDateTime timestamp) {
        log.info("AUDIT: Project completed - ProjectId: {}, UserId: {}, Timestamp: {}",
                projectId, userId, timestamp);
    }

    @Override
    public void logTaskCreated(UUID taskId, UUID projectId, UUID userId, LocalDateTime timestamp) {
        log.info("AUDIT: Task created - TaskId: {}, ProjectId: {}, UserId: {}, Timestamp: {}",
                taskId, projectId, userId, timestamp);
    }

    @Override
    public void logTaskCompleted(UUID taskId, UUID userId, LocalDateTime timestamp) {
        log.info("AUDIT: Task completed - TaskId: {}, UserId: {}, Timestamp: {}",
                taskId, userId, timestamp);
    }

    @Override
    public void logTaskAssigned(UUID taskId, UUID assignedTo, UUID assignedBy, LocalDateTime timestamp) {
        log.info("AUDIT: Task assigned - TaskId: {}, AssignedTo: {}, AssignedBy: {}, Timestamp: {}",
                taskId, assignedTo, assignedBy, timestamp);
    }

    @Override
    public void logUserAction(String action, UUID userId, String details, LocalDateTime timestamp) {
        log.info("User Action - Action: {}, UserId: {}, Details: {}, Timestamp: {}",
                action, userId, details, timestamp);
    }

    @Override
    public void log(String action, String details, UUID entityId) {
        log.info("Audit Log - Action: {}, Details: {}, EntityId: {}", action, details, entityId);
    }
}
