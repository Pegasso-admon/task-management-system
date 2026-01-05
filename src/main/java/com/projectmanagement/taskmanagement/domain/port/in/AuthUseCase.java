package com.projectmanagement.taskmanagement.domain.port.in;

/**
 * Use case for authentication operations.
 */
public interface AuthUseCase {

    /**
     * Registers a new user.
     *
     * @param username the username
     * @param email    the email address
     * @param password the password
     * @return the generated token
     */
    com.projectmanagement.taskmanagement.domain.model.AuthResult register(String username, String email,
            String password);

    /**
     * Authenticates a user.
     *
     * @param username the username
     * @param password the password
     * @return the generated token
     */
    com.projectmanagement.taskmanagement.domain.model.AuthResult login(String username, String password);
}
