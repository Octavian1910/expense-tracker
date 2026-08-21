package com.bootcamp.expensetracker.repository;

import com.bootcamp.expensetracker.model.Expense;
import com.bootcamp.expensetracker.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test: real ExpenseRepository/UserRepository against an
 * in-memory H2 database (see src/test/resources/application-test.properties)
 * instead of the mocks used in ExpenseServiceImplTest.
 */
@SpringBootTest
@ActiveProfiles("test")
class ExpenseRepositoryIT {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    void findByUserOrderByDateDesc_returnsOnlyThatUsersOwnExpenses() {
        User alice = userRepository.save(User.builder()
                .username("alice")
                .email("alice@example.com")
                .password("hashed-password")
                .build());
        User bob = userRepository.save(User.builder()
                .username("bob")
                .email("bob@example.com")
                .password("hashed-password")
                .build());

        expenseRepository.save(Expense.builder()
                .title("Coffee")
                .amount(new BigDecimal("3.50"))
                .date(LocalDate.now())
                .user(alice)
                .build());
        expenseRepository.save(Expense.builder()
                .title("Train ticket")
                .amount(new BigDecimal("12.00"))
                .date(LocalDate.now())
                .user(bob)
                .build());

        List<Expense> aliceExpenses = expenseRepository.findByUserOrderByDateDesc(alice);

        assertThat(aliceExpenses).hasSize(1);
        assertThat(aliceExpenses.get(0).getTitle()).isEqualTo("Coffee");
    }

    @Test
    @Transactional
    void findByUserOrderByDateDesc_ordersMostRecentExpenseFirst() {
        User alice = userRepository.save(User.builder()
                .username("alice")
                .email("alice@example.com")
                .password("hashed-password")
                .build());

        expenseRepository.save(Expense.builder()
                .title("Older")
                .amount(BigDecimal.TEN)
                .date(LocalDate.now().minusDays(5))
                .user(alice)
                .build());
        expenseRepository.save(Expense.builder()
                .title("Newer")
                .amount(BigDecimal.ONE)
                .date(LocalDate.now())
                .user(alice)
                .build());

        List<Expense> results = expenseRepository.findByUserOrderByDateDesc(alice);

        assertThat(results).extracting(Expense::getTitle)
                .containsExactly("Newer", "Older");
    }
}
