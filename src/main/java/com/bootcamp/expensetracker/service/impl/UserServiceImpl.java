package com.bootcamp.expensetracker.service.impl;

import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.repository.UserRepository;
import com.bootcamp.expensetracker.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pre-built: handles user registration logic.
 *
 * Notice the layered architecture:
 *   Controller → Service → Repository
 * Controllers handle HTTP; services contain business logic; repositories talk to the DB.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User register(User user) {
        // 1. Uniqueness checks
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("An account with that email already exists.");
        }

        // 2. Encode the plain-text password before saving — NEVER store plain text!
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 3. Set default role
        user.setRole("ROLE_USER");

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
    }
}
