package com.bootcamp.expensetracker.config;

import com.bootcamp.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

/**
 * Pre-built: configures Spring Security for the application.
 *
 * Key concepts covered here:
 *  - UserDetailsService: loads user data from the DB at login
 *  - PasswordEncoder: BCrypt hashing (never plain text)
 *  - SecurityFilterChain: which URLs are public vs protected
 *  - Form login & logout configuration
 *
 * Students will revisit this in Week 3 to add method-level security (@PreAuthorize).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity          // Enables @PreAuthorize / @PostAuthorize on service methods
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;

    // ── Password Encoder ─────────────────────────────────────────────────────

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ── UserDetailsService ───────────────────────────────────────────────────

    /**
     * Spring Security calls this at login to load the user from the database.
     * We map our User entity to Spring's UserDetails object.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByUsername(username)
                .map(user -> new org.springframework.security.core.userdetails.User(
                        user.getUsername(),
                        user.getPassword(),
                        List.of(new SimpleGrantedAuthority(user.getRole()))
                ))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    // ── Authentication Provider ──────────────────────────────────────────────

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── HTTP Security Rules ──────────────────────────────────────────────────

    /**
     * Defines which URLs are public (registration, login, CSS/JS) and which
     * require authentication (everything else).
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Public pages — no login required
                .requestMatchers("/auth/register", "/auth/login", "/css/**", "/js/**").permitAll()
                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")           // Our custom login page
                .loginProcessingUrl("/auth/login")  // Spring processes POST to this URL
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/auth/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
