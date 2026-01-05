package com.projectmanagement.taskmanagement.domain.port.out;

import java.util.UUID;

public interface NotificationPort {

    void notifyProjectCreated(UUID projectId, UUID ownerId);

    void notifyProjectActivated(UUID projectId, UUID ownerId);

    void notifyTaskAssigned(UUID taskId, UUID assignedTo);

    void notifyTaskCompleted(UUID taskId, UUID projectOwnerId);

    void notifyTaskOverdue(UUID taskId, UUID assignedTo);

    void sendEmail(String to, String subject, String body);
}
