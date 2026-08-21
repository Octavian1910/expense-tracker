package com.bootcamp.expensetracker.service.impl;

import com.bootcamp.expensetracker.mapper.CategoryTotal;
import com.bootcamp.expensetracker.mapper.PaymentMethodTotal;
import com.bootcamp.expensetracker.mapper.TagReportRow;
import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.model.Tag;
import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.repository.ExpenseRepository;
import com.bootcamp.expensetracker.service.ExpenseService;
import com.bootcamp.expensetracker.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public List<Expense> findAllForUser(String username) {
        User user = userService.findByUsername(username);
        return expenseRepository.findByUserOrderByDateDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Expense> findAllForUserInDateRange(String username, LocalDate from, LocalDate to) {
        User user = userService.findByUsername(username);

        if (from == null) {
            from = LocalDate.of(1900, 1, 1);
        }

        if (to == null) {
            to = LocalDate.of(3000, 12, 31);
        }

        return expenseRepository.findByUserAndDateRange(user, from, to);
    }

    @Override
    @Transactional
    public Expense save(Expense expense, String username) {
        User user = userService.findByUsername(username);
        if (expense.getId() != null) {
            // Editing an existing expense — make sure it actually belongs to this user
            // before letting the update through.
            findById(expense.getId(), username);
        }
        expense.setUser(user);
        return expenseRepository.save(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public Expense findById(Long id, String username) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expense not found: " + id));
        if (!expense.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to access this expense.");
        }
        return expense;
    }

    @Override
    @Transactional
    public void deleteById(Long id, String username) {
        Expense expense = findById(id, username);
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Expense> search(String username, Optional<Long> categoryId, Optional<String> keyword) {
        List<Expense> results = findAllForUser(username);

        if (categoryId.isPresent()) {
            results = results.stream()
                    .filter(e -> e.getCategory() != null
                            && e.getCategory().getId().equals(categoryId.get()))
                    .toList();
        }

        if (keyword.isPresent()) {
            results = results.stream()
                    .filter(e -> e.getTitle() != null
                            && e.getTitle().toLowerCase().contains(keyword.get().toLowerCase()))
                    .toList();
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal monthlyTotal(String username) {
        User user = userService.findByUsername(username);
        LocalDate today = LocalDate.now();
        BigDecimal total = expenseRepository.sumForMonth(user, today.getMonthValue(), today.getYear());
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(readOnly = true)
    public String topCategory(String username) {
        User user = userService.findByUsername(username);
        List<CategoryTotal> totals = expenseRepository.sumByCategory(user);
        return totals.stream()
                .max(Comparator.comparing(CategoryTotal::total))
                .map(CategoryTotal::name)
                .orElse(null);
    }

    private void updateMaps(String tagName,
                            BigDecimal amount,
                            Map<String, BigDecimal> totals,
                            Map<String, Integer> counts) {
        if (totals.containsKey(tagName)) {
            BigDecimal current = totals.get(tagName);
            totals.put(tagName, current.add(amount));
            counts.put(tagName, counts.get(tagName) + 1);
        } else {
            totals.put(tagName, amount);
            counts.put(tagName, 1);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagReportRow> tagReport(String username,
                                        LocalDate from,
                                        LocalDate to) {

        List<Expense> expenses = findAllForUserInDateRange(username, from, to);
        Map<String, BigDecimal> totals = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();

        for (Expense expense : expenses) {
            if (expense.getTags().isEmpty()) {
                updateMaps("Untagged", expense.getAmount(), totals, counts);
            } else {
                for (Tag tag : expense.getTags()) {
                    updateMaps(tag.getName(), expense.getAmount(), totals, counts);
                }

            }
        }

        List<TagReportRow> reports = new ArrayList<>();
        for (String tagName : totals.keySet()) {
            BigDecimal total = totals.get(tagName);
            Integer count = counts.get(tagName);
            TagReportRow row = new TagReportRow(tagName, total, count);
            reports.add(row);
        }
        reports.sort(Comparator.comparing(TagReportRow::total).reversed());
        return reports;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentMethodTotal> getPaymentMethodReport(String username, Optional<LocalDate> fromDate, Optional<LocalDate> toDate) {
        User user = userService.findByUsername(username);
        LocalDate from = fromDate.orElse(null);
        LocalDate to = toDate.orElse(null);

        List<PaymentMethodTotal> rows = expenseRepository.sumByPaymentMethod(user, from, to);
        return rows.stream()
                .map(row -> new PaymentMethodTotal(
                        row.paymentMethod(),
                        row.totalSpent(),
                        row.transactionCount(),
                        row.averageAmount()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportTagReportCsv(String username,
                                     LocalDate from,
                                     LocalDate to) {
        List<TagReportRow> report = tagReport(username, from, to);

        if (report.isEmpty()) {
            return "There are no expenses."
                    .getBytes(StandardCharsets.UTF_8);
        }

        StringBuilder csv = new StringBuilder();

        csv.append("Tag,Total,Expense Count\n");

        for (TagReportRow row : report) {
            csv.append(row.tagName())
                    .append(",")
                    .append(row.total())
                    .append(",")
                    .append(row.expenseCount())
                    .append("\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }
}

