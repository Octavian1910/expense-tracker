package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;

public record TagReportRow(
        String tagName,
        BigDecimal total,
        int expenseCount
) {
}
