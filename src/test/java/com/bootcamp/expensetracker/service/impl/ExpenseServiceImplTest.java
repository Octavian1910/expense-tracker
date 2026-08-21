package com.bootcamp.expensetracker.service.impl;

import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.model.User;
import com.bootcamp.expensetracker.repository.ExpenseRepository;
import com.bootcamp.expensetracker.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Service unit test: ExpenseServiceImpl in isolation, with its repository
 * and UserService collaborators mocked out — no Spring context, no database.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ExpenseServiceImpl expenseService;

    @Test
    void save_assignsCurrentUserAndDelegatesToRepository() {
        User alice = User.builder().username("alice").build();
        Expense expense = Expense.builder()
                .title("Coffee")
                .amount(new BigDecimal("3.50"))
                .date(LocalDate.now())
                .build();

        when(userService.findByUsername("alice")).thenReturn(alice);
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result = expenseService.save(expense, "alice");

        assertThat(result).isSameAs(expense);
        assertThat(expense.getUser()).isSameAs(alice);
        verify(expenseRepository, times(1)).save(expense);
    }

    @Test
    void save_onUpdate_rejectsExpenseThatBelongsToAnotherUser() {
        User alice = User.builder().username("alice").build();
        Expense existing = Expense.builder().id(1L).user(alice).build();
        Expense edited = Expense.builder()
                .id(1L)
                .title("Hijacked")
                .amount(new BigDecimal("1.00"))
                .date(LocalDate.now())
                .build();

        when(expenseRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> expenseService.save(edited, "bob"))
                .isInstanceOf(AccessDeniedException.class);

        verify(expenseRepository, never()).save(any());
    }

    @Test
    void findById_returnsExpense_whenOwnedByCurrentUser() {
        User alice = User.builder().username("alice").build();
        Expense expense = Expense.builder().id(1L).user(alice).build();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        Expense result = expenseService.findById(1L, "alice");

        assertThat(result).isSameAs(expense);
    }

    @Test
    void findById_throwsAccessDenied_whenExpenseBelongsToAnotherUser() {
        User alice = User.builder().username("alice").build();
        Expense expense = Expense.builder().id(1L).user(alice).build();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        assertThatThrownBy(() -> expenseService.findById(1L, "bob"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void findById_throwsEntityNotFound_whenExpenseDoesNotExist() {
        when(expenseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.findById(99L, "alice"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void deleteById_deletesOnlyWhenCallerOwnsTheExpense() {
        User alice = User.builder().username("alice").build();
        Expense expense = Expense.builder().id(1L).user(alice).build();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        expenseService.deleteById(1L, "alice");

        verify(expenseRepository, times(1)).delete(expense);
    }

    @Test
    void deleteById_throwsAccessDenied_andNeverDeletes_whenNotOwner() {
        User alice = User.builder().username("alice").build();
        Expense expense = Expense.builder().id(1L).user(alice).build();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        assertThatThrownBy(() -> expenseService.deleteById(1L, "bob"))
                .isInstanceOf(AccessDeniedException.class);

        verify(expenseRepository, never()).delete(any());
    }

    @Test
    void monthlyTotal_returnsZero_insteadOfNull_whenNoExpensesThisMonth() {
        User alice = User.builder().username("alice").build();
        when(userService.findByUsername("alice")).thenReturn(alice);
        when(expenseRepository.sumForMonth(eq(alice), anyInt(), anyInt())).thenReturn(null);

        BigDecimal total = expenseService.monthlyTotal("alice");

        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
