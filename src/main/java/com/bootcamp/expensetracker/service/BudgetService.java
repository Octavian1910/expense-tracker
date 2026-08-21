package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.model.Budget;

import java.util.List;

public interface BudgetService {

    List<Budget> findAllForUser(String username);

    Budget save(Budget budget, String username);

    Budget findById(Long id, String username);

    void deleteById(Long id, String username);
}
