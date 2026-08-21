package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CategorySpendingReport(List<CategorySpendingRow> rows,
                                     BigDecimal total,
                                     LocalDate from,
                                     LocalDate to,
                                     boolean invalidDateRange) {
}
