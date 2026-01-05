package com.projectmanagement.taskmanagement.domain.port.out;

import com.projectmanagement.taskmanagement.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface CurrentUserPort {

    Optional<User> getCurrentUser();

    UUID getCurrentUserId();

    boolean isAuthenticated();

    boolean hasRole(String role);
}
