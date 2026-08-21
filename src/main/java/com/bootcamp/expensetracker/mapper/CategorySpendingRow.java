package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;

public record CategorySpendingRow(String category, BigDecimal total, BigDecimal percentage) {
}
