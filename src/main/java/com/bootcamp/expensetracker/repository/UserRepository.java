package com.bootcamp.expensetracker.repository;

import com.bootcamp.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Pre-built: provides DB access for the User entity.
 *
 * Spring Data JPA generates the SQL for all methods automatically.
 * Students will create similar repositories for Expense and Category in Week 2.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Used by Spring Security to load a user by their username at login. */
    Optional<User> findByUsername(String username);

    /** Used during registration to check for duplicate usernames. */
    boolean existsByUsername(String username);

    /** Used during registration to check for duplicate email addresses. */
    boolean existsByEmail(String email);
}
