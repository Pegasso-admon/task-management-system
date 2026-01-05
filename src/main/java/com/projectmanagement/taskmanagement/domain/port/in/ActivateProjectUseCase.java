package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Project;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.ProjectId;

import java.util.UUID;

public interface ActivateProjectUseCase {

    Project activateProject(ActivateProjectCommand command);

    record ActivateProjectCommand(
            UUID projectId,
            UUID requestingUserId) {
        public ActivateProjectCommand {
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
            // requestingUserId can be null if internal service fetches it
        }
    }
}
