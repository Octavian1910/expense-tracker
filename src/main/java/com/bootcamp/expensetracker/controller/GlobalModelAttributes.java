package com.bootcamp.expensetracker.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Exposes request-derived attributes to every view.
 *
 * Thymeleaf 3.1 no longer allows templates to access #request directly,
 * so the current URI is added to the model here for the navbar's
 * "active link" highlighting in layout/base.html.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
