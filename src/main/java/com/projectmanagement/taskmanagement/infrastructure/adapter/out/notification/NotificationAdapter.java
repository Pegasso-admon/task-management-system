package com.projectmanagement.taskmanagement.infrastructure.adapter.out.notification;

import com.projectmanagement.taskmanagement.domain.port.out.NotificationPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class NotificationAdapter implements NotificationPort {

    @Override
    public void notifyProjectCreated(UUID projectId, UUID ownerId) {
        log.info("NOTIFICATION: Project created - ProjectId: {}, OwnerId: {}", projectId, ownerId);
        // TODO: Implement actual notification logic (email, push notification, etc.)
    }

    @Override
    public void notifyProjectActivated(UUID projectId, UUID ownerId) {
        log.info("NOTIFICATION: Project activated - ProjectId: {}, OwnerId: {}", projectId, ownerId);
        // TODO: Implement actual notification logic
    }

    @Override
    public void notifyTaskAssigned(UUID taskId, UUID assignedTo) {
        log.info("NOTIFICATION: Task assigned - TaskId: {}, AssignedTo: {}", taskId, assignedTo);
        // TODO: Implement actual notification logic
    }

    @Override
    public void notifyTaskCompleted(UUID taskId, UUID projectOwnerId) {
        log.info("NOTIFICATION: Task completed - TaskId: {}, ProjectOwnerId: {}", taskId, projectOwnerId);
        // TODO: Implement actual notification logic
    }

    @Override
    public void notifyTaskOverdue(UUID taskId, UUID assignedTo) {
        log.info("NOTIFICATION: Task overdue - TaskId: {}, AssignedTo: {}", taskId, assignedTo);
        // TODO: Implement actual notification logic
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        log.info("NOTIFICATION: Sending email - To: {}, Subject: {}", to, subject);
        // TODO: Implement actual email sending logic
    }
}
