package com.projectmanagement.taskmanagement.domain.port.out;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Port for audit logging operations.
 */
public interface AuditLogPort {

    void logProjectCreated(UUID projectId, UUID userId, LocalDateTime timestamp);

    void logProjectActivated(UUID projectId, UUID userId, LocalDateTime timestamp);

    void logProjectCompleted(UUID projectId, UUID userId, LocalDateTime timestamp);

    void logTaskCreated(UUID taskId, UUID projectId, UUID userId, LocalDateTime timestamp);

    void logTaskCompleted(UUID taskId, UUID userId, LocalDateTime timestamp);

    void logTaskAssigned(UUID taskId, UUID assignedTo, UUID assignedBy, LocalDateTime timestamp);

    void logUserAction(String action, UUID userId, String details, LocalDateTime timestamp);

    /**
     * Generic log method for audit events.
     *
     * @param action   the action performed
     * @param details  additional details
     * @param entityId the entity ID related to the action
     */
    void log(String action, String details, UUID entityId);
}
