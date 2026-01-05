package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.adapter;

import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;
import com.projectmanagement.taskmanagement.domain.port.out.UserRepositoryPort;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementation for User repository port.
 * Bridges the domain layer with JPA persistence infrastructure.
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;
    private final UserPersistenceMapper userPersistenceMapper;

    @Override
    public User save(User user) {
        UserEntity entity = userPersistenceMapper.toEntity(user);
        UserEntity savedEntity = userJpaRepository.save(entity);
        return userPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaRepository.findById(id)
                .map(userPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username)
                .map(userPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return userJpaRepository.findByEmail(email.getValue())
                .map(userPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return userJpaRepository.existsByEmail(email.getValue());
    }

    @Override
    public void deleteById(UUID id) {
        userJpaRepository.deleteById(id);
    }
}
