package com.projectmanagement.taskmanagement.infrastructure.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    // Use case beans are automatically created by @Service annotation
    // This class is here for explicit bean configuration if needed

    // Example of manual bean configuration (optional):
    // @Bean
    // public CreateProjectUseCase createProjectUseCase(
    // ProjectRepositoryPort projectRepository,
    // AuditLogPort auditLogPort,
    // NotificationPort notificationPort) {
    // return new CreateProjectService(projectRepository, auditLogPort,
    // notificationPort);
    // }
}
