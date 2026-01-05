package com.projectmanagement.taskmanagement.domain.port.out;

import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(Email email);

    boolean existsByUsername(String username);

    boolean existsByEmail(Email email);

    void deleteById(UUID id);
}
