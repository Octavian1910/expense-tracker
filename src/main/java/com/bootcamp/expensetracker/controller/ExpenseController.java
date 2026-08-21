package com.bootcamp.expensetracker.controller;

import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.model.PaymentMethod;
import com.bootcamp.expensetracker.service.CategoryService;
import com.bootcamp.expensetracker.service.ExpenseService;
import com.bootcamp.expensetracker.service.TagService;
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

import java.util.Optional;

@Controller
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final MessageSource messageSource;

    @GetMapping
    public String list(@RequestParam Optional<Long> categoryId,
                        @RequestParam Optional<String> keyword,
                        @AuthenticationPrincipal UserDetails currentUser,
                        Model model) {
        model.addAttribute("expenses",
                expenseService.search(currentUser.getUsername(), categoryId, keyword));
        model.addAttribute("categories", categoryService.findAll());
        return "expenses/list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("expense", new Expense());
        addFormReferenceData(model);
        return "expenses/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Expense expense,
                        BindingResult result,
                        @AuthenticationPrincipal UserDetails currentUser,
                        Model model,
                        RedirectAttributes ra) {
        if (result.hasErrors()) {
            addFormReferenceData(model);
            return "expenses/form";
        }
        boolean isNew = expense.getId() == null;
        expenseService.save(expense, currentUser.getUsername());
        ra.addFlashAttribute("successMsg", msg(isNew ? "expense.flash.added" : "expense.flash.updated"));
        return "redirect:/expenses";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails currentUser,
                            Model model) {
        model.addAttribute("expense", expenseService.findById(id, currentUser.getUsername()));
        addFormReferenceData(model);
        return "expenses/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails currentUser,
                          RedirectAttributes ra) {
        expenseService.deleteById(id, currentUser.getUsername());
        ra.addFlashAttribute("successMsg", msg("expense.flash.deleted"));
        return "redirect:/expenses";
    }

    private void addFormReferenceData(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
