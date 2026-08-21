package com.bootcamp.expensetracker.service.impl;

import com.bootcamp.expensetracker.model.Budget;
import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.repository.BudgetRepository;
import com.bootcamp.expensetracker.service.BudgetService;
import com.bootcamp.expensetracker.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<Budget> findAllForUser(String username) {
        User user = userService.findByUsername(username);
        return budgetRepository.findByUser(user);
    }

    @Override
    @Transactional
    public Budget save(Budget budget, String username) {
        User user = userService.findByUsername(username);
        if (budget.getId() != null) {
            // Editing an existing budget — make sure it belongs to this user.
            findById(budget.getId(), username);
        }
        budget.setUser(user);
        return budgetRepository.save(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public Budget findById(Long id, String username) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found: " + id));
        if (!budget.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to access this budget.");
        }
        return budget;
    }

    @Override
    @Transactional
    public void deleteById(Long id, String username) {
        Budget budget = findById(id, username);
        budgetRepository.delete(budget);
    }
}
