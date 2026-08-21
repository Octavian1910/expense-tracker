package com.bootcamp.expensetracker.mapper;

import java.util.List;

public final class MonthlyTrendCsv {

    private static final String HEADER = "Luna,Total,Tranzactii,Variatie";
    private static final String NEWLINE = "\r\n";

    private MonthlyTrendCsv() {
    }

    public static String build(List<MonthlyTrendRow> rows) {
        StringBuilder builder = new StringBuilder(HEADER).append(NEWLINE);
        for (MonthlyTrendRow row : rows) {
            builder.append(row.monthKey()).append(',')
                    .append(row.total().toPlainString()).append(',')
                    .append(row.transactionCount()).append(',')
                    .append(escape(row.changeDisplay()))
                    .append(NEWLINE);
        }
        return builder.toString();
    }

    private static String escape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}