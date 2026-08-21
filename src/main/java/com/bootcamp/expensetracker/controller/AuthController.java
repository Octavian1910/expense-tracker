package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pre-built: handles user registration and the login page.
 *
 * Note that Spring Security intercepts and handles the actual POST to /auth/login
 * automatically — we only need to show the login form (GET).
 */
@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final MessageSource messageSource;

    // ── Login ────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", msg("login.error"));
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", msg("login.logoutMsg"));
        }
        return "auth/login";  // → templates/auth/login.html
    }

    // ── Registration ─────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";  // → templates/auth/register.html
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";  // Stay on the form and show validation errors
        }

        try {
            userService.register(user);
            redirectAttributes.addFlashAttribute("successMsg", msg("register.success"));
            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {
            // Username or email already taken
            result.rejectValue("username", "error.user", e.getMessage());
            return "auth/register";
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
