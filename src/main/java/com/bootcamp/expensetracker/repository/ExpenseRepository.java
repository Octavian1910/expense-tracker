package com.bootcamp.expensetracker.repository;

import com.bootcamp.expensetracker.mapper.CategoryTotal;
import com.bootcamp.expensetracker.mapper.PaymentMethodTotal;
import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserOrderByDateDesc(User user);

    List<Expense> findAllByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(e.amount) FROM Expense e " +
            "WHERE e.user = :user AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    BigDecimal sumForMonth(@Param("user") User user, @Param("month") int month, @Param("year") int year);

    @Query("SELECT new com.bootcamp.expensetracker.mapper.CategoryTotal(e.category.name, SUM(e.amount)) " +
            "FROM Expense e WHERE e.user = :user GROUP BY e.category.name")
    List<CategoryTotal> sumByCategory(@Param("user") User user);

    @Query("SELECT YEAR(e.date), MONTH(e.date), SUM(e.amount), COUNT(e) " +
            "FROM Expense e " +
            "WHERE e.user = :user AND e.date >= :start " +
            "GROUP BY YEAR(e.date), MONTH(e.date)")
    List<Object[]> aggregateByMonth(@Param("user") User user, @Param("start") LocalDate start);

    @Query("SELECT MIN(e.date) FROM Expense e WHERE e.user = :user")
    LocalDate findEarliestDateForUser(@Param("user") User user);

    @Query("SELECT new com.bootcamp.expensetracker.mapper.PaymentMethodTotal(" +
            "e.paymentMethod, SUM(e.amount), COUNT(e), AVG(e.amount)) " +
            "FROM Expense e " +
            "WHERE e.user = :user " +
            "AND (cast(:fromDate as LocalDate) IS NULL OR e.date >= :fromDate) " +
            "AND (cast(:toDate as LocalDate) IS NULL OR e.date <= :toDate) " +
            "GROUP BY e.paymentMethod " +
            "ORDER BY SUM(e.amount) DESC")
    List<PaymentMethodTotal> sumByPaymentMethod(
            @Param("user") User user,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);

    @Query("SELECT e FROM Expense e " +
            "WHERE e.user = :user " +
            "AND e.date >= :fromDate " +
            "AND e.date <= :toDate " +
            "ORDER BY e.date DESC")
    List<Expense> findByUserAndDateRange(
            @Param("user") User user,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);

    @Query("SELECT new com.bootcamp.expensetracker.mapper.CategoryTotal(e.category.name, SUM(e.amount)) " +
            "FROM Expense e " +
            "WHERE e.user = :user AND e.category IS NOT NULL " +
            "AND MONTH(e.date) = :month AND YEAR(e.date) = :year " +
            "GROUP BY e.category.name")
    List<CategoryTotal> sumByCategoryForMonth(@Param("user") User user,
                                              @Param("month") int month,
                                              @Param("year") int year);

    @Query("SELECT new com.bootcamp.expensetracker.mapper.CategoryTotal(COALESCE(e.category.name, 'Uncategorised'), SUM(e.amount)) " +
            "FROM Expense e " +
            "WHERE e.user = :user AND e.date BETWEEN :from AND :to " +
            "GROUP BY COALESCE(e.category.name, 'Uncategorised') " +
            "ORDER BY SUM(e.amount) DESC")
    List<CategoryTotal> sumByCategoryInRange(@Param("user") User user,
                                             @Param("from") LocalDate from,
                                             @Param("to") LocalDate to);

}
