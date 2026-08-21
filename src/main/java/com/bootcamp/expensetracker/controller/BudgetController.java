package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.model.Budget;
import com.bootcamp.expensetracker.service.BudgetService;
import com.bootcamp.expensetracker.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final CategoryService categoryService;
    private final MessageSource messageSource;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        model.addAttribute("budgets", budgetService.findAllForUser(currentUser.getUsername()));
        return "budgets/list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("budget", new Budget());
        model.addAttribute("categories", categoryService.findAll());
        return "budgets/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Budget budget,
                        BindingResult result,
                        @AuthenticationPrincipal UserDetails currentUser,
                        Model model,
                        RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "budgets/form";
        }
        boolean isNew = budget.getId() == null;
        budgetService.save(budget, currentUser.getUsername());
        ra.addFlashAttribute("successMsg", msg(isNew ? "budget.flash.added" : "budget.flash.updated"));
        return "redirect:/budgets";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails currentUser,
                            Model model) {
        model.addAttribute("budget", budgetService.findById(id, currentUser.getUsername()));
        model.addAttribute("categories", categoryService.findAll());
        return "budgets/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails currentUser,
                          RedirectAttributes ra) {
        budgetService.deleteById(id, currentUser.getUsername());
        ra.addFlashAttribute("successMsg", msg("budget.flash.deleted"));
        return "redirect:/budgets";
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
