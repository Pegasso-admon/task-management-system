package com.projectmanagement.taskmanagement.domain.port.in;

import com.projectmanagement.taskmanagement.domain.model.Project;
import java.util.UUID;

public interface RevertProjectToDraftUseCase {

    Project revertToDraft(RevertProjectToDraftCommand command);

    record RevertProjectToDraftCommand(
            UUID projectId,
            UUID requestingUserId) {
        public RevertProjectToDraftCommand {
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
            // requestingUserId can be null if internally fetched
        }
    }
}
