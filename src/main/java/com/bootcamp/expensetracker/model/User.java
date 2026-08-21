package com.bootcamp.expensetracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

/**
 * Represents a registered user of the Expense Tracker.
 *
 * Pre-built: this entity is provided in the starter project.
 * Students do NOT need to modify it in Week 1-2.
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The username is also the login name (unique). */
    @NotBlank
    @Size(min = 3, max = 50)
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Stored as a BCrypt hash — never plain text.
     * The raw password is validated and encoded in UserService before saving.
     */
    @NotBlank
    @Column(nullable = false)
    private String password;

    /** Role string: "ROLE_USER" or "ROLE_ADMIN". */
    @Column(nullable = false)
    @Builder.Default
    private String role = "ROLE_USER";

    // ── Relationships ────────────────────────────────────────────────────────

    /**
     * TODO (Week 2): Add expenses relationship.
     * Uncomment when the Expense entity exists:
     *
     * @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
     * private List<Expense> expenses = new ArrayList<>();
     */
}
