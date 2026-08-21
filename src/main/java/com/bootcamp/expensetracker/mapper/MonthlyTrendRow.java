package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;

public record MonthlyTrendRow(
        String monthKey,
        String monthLabel,
        BigDecimal total,
        long transactionCount,
        String changeDisplay,
        String changeDirection) {
}