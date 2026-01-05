package com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.mapper;

import com.projectmanagement.taskmanagement.domain.model.User;
import com.projectmanagement.taskmanagement.domain.model.valueobjects.Email;
import com.projectmanagement.taskmanagement.infrastructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between User domain model and UserEntity persistence
 * model.
 * Follows the Hexagonal Architecture pattern by keeping domain and
 * infrastructure layers separate.
 */
@Component
public class UserPersistenceMapper {

    /**
     * Converts a User domain model to a UserEntity for persistence.
     *
     * @param user the domain model
     * @return the persistence entity
     */
    public UserEntity toEntity(User user) {
        return UserEntity.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail().getValue())
                .password(user.getPassword())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * Converts a UserEntity from persistence to a User domain model.
     *
     * @param entity the persistence entity
     * @return the domain model
     */
    public User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(Email.of(entity.getEmail()))
                .password(entity.getPassword())
                .role(entity.getRole())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
