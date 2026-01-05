package com.projectmanagement.taskmanagement.application.service;

import com.projectmanagement.taskmanagement.domain.exception.BusinessRuleViolationException;
import com.projectmanagement.taskmanagement.domain.exception.ProjectNotFoundException;
import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.port.in.RevertProjectToDraftUseCase;
import com.projectmanagement.taskmanagement.domain.port.out.AuditLogPort;
import com.projectmanagement.taskmanagement.domain.port.out.CurrentUserPort;
import com.projectmanagement.taskmanagement.domain.port.out.ProjectRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RevertProjectToDraftService implements RevertProjectToDraftUseCase {

    private final ProjectRepositoryPort projectRepositoryPort;
    private final AuditLogPort auditLogPort;
    private final CurrentUserPort currentUserPort;

    @Override
    public Project revertToDraft(RevertProjectToDraftCommand command) {
        Project project = projectRepositoryPort.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with ID: " + command.projectId()));

        // Security check: only owner can revert to draft
        // TODO: In a real app, this might be handled by security annotations or policy
        // service
        // For now, we reuse the logic seen in other services or trust the controller to
        // handle it?
        // Let's implement ownership check here for safety.

        UUID currentUserId = command.requestingUserId();
        if (currentUserId == null) {
            currentUserId = currentUserPort.getCurrentUserId();
        }

        // Note: Admin might be able to do this too, but specs say "Owner".
        // Assuming CurrentUserPort gives strict user ID.

        if (!project.getOwnerId().equals(currentUserId)) {
            // Or maybe we should throw UnauthorizedAccessException?
            // But existing code uses BusinessRuleViolationException for some checks.
            // Let's look at existing patterns.
            // Actually, `ActivateProjectService.java` didn't check ownership explicitly?
            // Let's assume the controller/security layer handles basic auth, ensuring we
            // have a user.
            // Here we enforce "Owner only".
            throw new BusinessRuleViolationException("Only the project owner can revert it to draft");
        }

        project.revertToDraft();

        Project savedProject = projectRepositoryPort.save(project);

        auditLogPort.logUserAction(
                "PROJECT_updated",
                currentUserId,
                "Project " + savedProject.getId() + " reverted to DRAFT status",
                LocalDateTime.now());

        return savedProject;
    }
}
