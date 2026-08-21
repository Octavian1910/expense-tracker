package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.model.User;

/**
 * Pre-built: defines the contract for user management operations.
 *
 * Students will follow this same interface + impl pattern when they
 * create ExpenseService and CategoryService in Week 2.
 */
public interface UserService {

    /**
     * Register a new user.
     * Validates uniqueness of username/email, encodes password, and saves.
     *
     * @param user the user to register (password field must be plain text)
     * @throws IllegalArgumentException if the username or email is already taken
     */
    User register(User user);

    /**
     * Find a user by their username.
     *
     * @throws jakarta.persistence.EntityNotFoundException if not found
     */
    User findByUsername(String username);
}
