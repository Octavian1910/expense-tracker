package com.bootcamp.expensetracker.mapper;

import com.bootcamp.expensetracker.model.BudgetStatus;

import java.math.BigDecimal;

public record BudgetVsActualRow(String category, BigDecimal limit, BigDecimal actual,
                         BigDecimal diff, BudgetStatus status) {}
