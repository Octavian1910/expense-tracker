package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.mapper.MonthlyTrendRow;
import com.bootcamp.expensetracker.mapper.BudgetVsActualRow;
import com.bootcamp.expensetracker.mapper.CategorySpendingReport;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReportService {

    List<MonthlyTrendRow> monthlyTrend(String username);

    CategorySpendingReport categorySpending(String username, Optional<LocalDate> from, Optional<LocalDate> to);

    String categorySpendingCsv(String username, Optional<LocalDate> from, Optional<LocalDate> to);

    List<BudgetVsActualRow> budgetVsActual(String username, LocalDate from, LocalDate to);
}
