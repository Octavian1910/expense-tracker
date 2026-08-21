package com.bootcamp.expensetracker.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public final class MonthlyTrendMapper {

    private static final Locale RO = Locale.forLanguageTag("ro");
    private static final DateTimeFormatter KEY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private static final String DASH = "-";
    private static final String UP = "up";
    private static final String DOWN = "down";
    private static final String NONE = "none";

    private MonthlyTrendMapper() {
    }

    public static MonthlyTrendRow toRow(YearMonth month, BigDecimal total, long count, BigDecimal previousTotal) {
        Change change = change(previousTotal, total);
        return new MonthlyTrendRow(
                month.format(KEY_FORMAT),
                label(month),
                total,
                count,
                change.label,
                change.direction());
    }

    private static String label(YearMonth month) {
        String name = month.getMonth().getDisplayName(TextStyle.FULL, RO);
        String capitalized = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        return capitalized + " " + month.getYear();
    }

    private static Change change(BigDecimal previous, BigDecimal current) {
        if (previous == null) {
            return new Change("", NONE);
        }
        if (current.compareTo(previous) == 0) {
            return new Change(DASH, NONE);
        }
        if (previous.signum() == 0) {
            return new Change("+100.00%", UP);
        }
        BigDecimal percent = current.subtract(previous)
                .multiply(HUNDRED)
                .divide(previous, 2, RoundingMode.HALF_UP);
        if (percent.signum() > 0) {
            return new Change("+" + percent.toPlainString() + "%", UP);
        }
        return new Change(percent.toPlainString() + "%", DOWN);
    }

    private record Change(String label, String direction) {
    }
}