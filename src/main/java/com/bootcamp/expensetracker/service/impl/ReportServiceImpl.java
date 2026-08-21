package com.bootcamp.expensetracker.service.impl;

import com.bootcamp.expensetracker.mapper.CategorySpendingReport;
import com.bootcamp.expensetracker.mapper.CategorySpendingRow;
import com.bootcamp.expensetracker.mapper.BudgetVsActualMapper;
import com.bootcamp.expensetracker.mapper.BudgetVsActualRow;
import com.bootcamp.expensetracker.mapper.*;
import com.bootcamp.expensetracker.mapper.*;
import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.repository.ExpenseRepository;
import com.bootcamp.expensetracker.service.BudgetService;
import com.bootcamp.expensetracker.service.BudgetService;
import com.bootcamp.expensetracker.service.ReportService;
import com.bootcamp.expensetracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.*;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final LocalDate BEGINNING_OF_TIME = LocalDate.of(1, 1, 1);
    private static final int MAX_WINDOW_MONTHS = 12;

    private final ExpenseRepository expenseRepository;
    private final BudgetService budgetService;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<BudgetVsActualRow> budgetVsActual(String username, LocalDate from, LocalDate to) {
        YearMonth month = YearMonth.from(from);
        User user = userService.findByUsername(username);

        Map<String, BigDecimal> actuals = expenseRepository
                .sumByCategoryForMonth(user, month.getMonthValue(), month.getYear())
                .stream()
                .collect(Collectors.toMap(CategoryTotal::name, CategoryTotal::total));

        return budgetService.findAllForUser(username).stream()
                .map(b -> BudgetVsActualMapper.toRow(b, actuals.get(b.getCategory().getName())))
                .sorted(Comparator.comparing(BudgetVsActualRow::category))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategorySpendingReport categorySpending(String username, Optional<LocalDate> from, Optional<LocalDate> to) {
        LocalDate startDate = from.orElse(BEGINNING_OF_TIME);
        LocalDate endDate = to.orElse(LocalDate.now());

        if (startDate.isAfter(endDate)) {
            return new CategorySpendingReport(new ArrayList<>(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), startDate, endDate, true);
        }

        User user = userService.findByUsername(username);
        List<CategoryTotal> totals = expenseRepository.sumByCategoryInRange(user, startDate, endDate);

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (CategoryTotal total : totals) {
            if (total != null && total.total() != null) {
                grandTotal = grandTotal.add(total.total());
            }
        }

        List<CategorySpendingRow> rows = new ArrayList<>();
        for (CategoryTotal total : totals) {
            String categoryName = total == null ? null : total.name();
            BigDecimal totalValue;

            if (total == null || total.total() == null) {
                totalValue = BigDecimal.ZERO;
            } else {
                totalValue = total.total();
            }

            BigDecimal percentageValue;
            if (grandTotal.signum() == 0) {
                percentageValue = BigDecimal.ZERO;
            } else {
                percentageValue = totalValue
                        .multiply(BigDecimal.valueOf(100))
                        .divide(grandTotal, 2, RoundingMode.HALF_UP);
            }

            rows.add(new CategorySpendingRow(
                    categoryName,
                    totalValue.setScale(2, RoundingMode.HALF_UP),
                    percentageValue
            ));
        }

        rows.sort((first, second) -> {
            int compareTotal = second.total().compareTo(first.total());
            if (compareTotal != 0) {
                return compareTotal;
            }
            return first.category().compareTo(second.category());
        });

        return new CategorySpendingReport(rows, grandTotal, startDate, endDate, false);
    }

    @Override
    @Transactional(readOnly = true)
    public String categorySpendingCsv(String username, Optional<LocalDate> from, Optional<LocalDate> to) {
        CategorySpendingReport report = categorySpending(username, from, to);
        StringBuilder csv = new StringBuilder();
        csv.append("Category,Total,Percentage\n");

        if (report.invalidDateRange()) {
            return csv.toString();
        }

        for (CategorySpendingRow row : report.rows()) {
            csv.append(csvEscape(row.category()));
            csv.append(',');
            csv.append(row.total().toPlainString());
            csv.append(',');
            csv.append(row.percentage().toPlainString());
            csv.append('%');
            csv.append('\n');
        }

        return csv.toString();
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyTrendRow> monthlyTrend(String username) {
        User user = userService.findByUsername(username);

        YearMonth currentMonth = YearMonth.now();
        YearMonth firstMonth = firstMonth(user, currentMonth);
        LocalDate start = firstMonth.atDay(1);

        Map<YearMonth, MonthAggregate> byMonth = new HashMap<>();
        for (Object[] row : expenseRepository.aggregateByMonth(user, start)) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal total = (BigDecimal) row[2];
            long count = ((Number) row[3]).longValue();
            byMonth.put(YearMonth.of(year, month), new MonthAggregate(total, count));
        }

        long monthCount = ChronoUnit.MONTHS.between(firstMonth, currentMonth) + 1;

        List<MonthlyTrendRow> rows = new ArrayList<>();
        BigDecimal previousTotal = null;
        for (long i = 0; i < monthCount; i++) {
            YearMonth month = firstMonth.plusMonths(i);
            MonthAggregate aggregate = byMonth.getOrDefault(month, MonthAggregate.empty());
            BigDecimal total = aggregate.total().setScale(2, RoundingMode.HALF_UP);

            rows.add(MonthlyTrendMapper.toRow(month, total, aggregate.count(), previousTotal));
            previousTotal = total;
        }
        return rows;
    }

    private YearMonth firstMonth(User user, YearMonth currentMonth) {
        YearMonth windowStart = currentMonth.minusMonths(MAX_WINDOW_MONTHS - 1L);
        LocalDate earliest = expenseRepository.findEarliestDateForUser(user);
        if (earliest == null) {
            return currentMonth;
        }
        YearMonth earliestMonth = YearMonth.from(earliest);
        return earliestMonth.isAfter(windowStart) ? earliestMonth : windowStart;
    }

    private record MonthAggregate(BigDecimal total, long count) {

        static MonthAggregate empty() {
            return new MonthAggregate(BigDecimal.ZERO, 0L);
        }
    }
}
