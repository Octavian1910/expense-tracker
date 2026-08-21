package com.bootcamp.expensetracker.repository;

import com.bootcamp.expensetracker.model.Budget;
import com.bootcamp.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUser(User user);
}
