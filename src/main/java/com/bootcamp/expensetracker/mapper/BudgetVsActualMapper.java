package com.bootcamp.expensetracker.mapper;

import com.bootcamp.expensetracker.model.Budget;
import com.bootcamp.expensetracker.model.BudgetStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BudgetVsActualMapper {

    private BudgetVsActualMapper() {
    }

    public static BudgetVsActualRow toRow(Budget budget, BigDecimal actualSpend) {
        BigDecimal limit = budget.getMonthlyLimit().setScale(2, RoundingMode.HALF_UP);
        BigDecimal actual = (actualSpend == null ? BigDecimal.ZERO : actualSpend)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal diff = actual.subtract(limit);

        return new BudgetVsActualRow(budget.getCategory().getName(), limit, actual, diff, statusOf(diff));
    }

    private static BudgetStatus statusOf(BigDecimal diff) {
        int cmp = diff.compareTo(BigDecimal.ZERO);
        if (cmp > 0) return BudgetStatus.OVER;
        if (cmp < 0) return BudgetStatus.UNDER;
        return BudgetStatus.ON;
    }
}
