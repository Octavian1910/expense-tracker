package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private static final int RECENT_EXPENSES_LIMIT = 5;

    private final ExpenseService expenseService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(
            @AuthenticationPrincipal UserDetails currentUser,
            Model model) {

        String username = currentUser.getUsername();
        model.addAttribute("username", username);

        List<Expense> expenses = expenseService.findAllForUser(username);

        model.addAttribute("monthlyTotal", expenseService.monthlyTotal(username));
        model.addAttribute("expenseCount", expenses.size());
        model.addAttribute("topCategory", expenseService.topCategory(username));
        model.addAttribute("recentExpenses", expenses.stream().limit(RECENT_EXPENSES_LIMIT).toList());

        return "dashboard/index";  // → templates/dashboard/index.html
    }
}
