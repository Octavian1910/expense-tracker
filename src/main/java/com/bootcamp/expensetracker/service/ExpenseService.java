package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.mapper.PaymentMethodTotal;
import com.bootcamp.expensetracker.mapper.TagReportRow;
import com.bootcamp.expensetracker.model.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseService {

    List<Expense> findAllForUser(String username);

    List<Expense> findAllForUserInDateRange(String username, LocalDate from, LocalDate to);

    Expense save(Expense expense, String username);

    Expense findById(Long id, String username);

    void deleteById(Long id, String username);

    List<Expense> search(String username, Optional<Long> categoryId, Optional<String> keyword);

    BigDecimal monthlyTotal(String username);

    String topCategory(String username);

    List<TagReportRow> tagReport(String username, LocalDate from, LocalDate to);

    byte[] exportTagReportCsv(String username, LocalDate from, LocalDate to);

    List<PaymentMethodTotal> getPaymentMethodReport(String username, Optional<LocalDate> fromDate, Optional<LocalDate> toDate) ;
}
