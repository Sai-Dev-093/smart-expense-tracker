
package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Budget;
import com.expensetracker.expensetracker.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BudgetRepositoryTest {

    @Autowired
    private BudgetRepository budgetRepository;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {

        budgetRepository.deleteAll();
        userRepository.deleteAll();

        user1 = new User();
        user1.setName("User One");
        user1.setEmail("user1@example.com");
        user1.setPassword("password");

        user1 = userRepository.save(user1);

        user2 = new User();
        user2.setName("User Two");
        user2.setEmail("user2@example.com");
        user2.setPassword("password");

        user2 = userRepository.save(user2);

        Budget budget1 = new Budget();
        budget1.setAmount(new BigDecimal("10000"));
        budget1.setMonth(11);
        budget1.setYear(2026);
        budget1.setUser(user1);

        budgetRepository.save(budget1);

        Budget budget2 = new Budget();
        budget2.setAmount(new BigDecimal("15000"));
        budget2.setMonth(12);
        budget2.setYear(2026);
        budget2.setUser(user1);

        budgetRepository.save(budget2);

        Budget budget3 = new Budget();
        budget3.setAmount(new BigDecimal("20000"));
        budget3.setMonth(11);
        budget3.setYear(2026);
        budget3.setUser(user2);

        budgetRepository.save(budget3);
    }

    @Test
    void testFindBudgetByUserMonthAndYear() {

        Optional<Budget> result =
                budgetRepository.findByUser_IdAndMonthAndYear(
                        user1.getId(), 11, 2026
                );

        assertTrue(result.isPresent());

        assertEquals(0,
                result.get().getAmount()
                        .compareTo(new BigDecimal("10000")));
    }

    @Test
    void testFindBudgetForDifferentMonth() {

        Optional<Budget> result =
                budgetRepository.findByUser_IdAndMonthAndYear(
                        user1.getId(), 12, 2026
                );

        assertTrue(result.isPresent());

        assertEquals(0,
                result.get().getAmount()
                        .compareTo(new BigDecimal("15000")));
    }

    @Test
    void testBudgetNotFoundForWrongMonth() {

        Optional<Budget> result =
                budgetRepository.findByUser_IdAndMonthAndYear(
                        user1.getId(), 1, 2026
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testUserCannotFindAnotherUsersBudget() {

        Optional<Budget> result =
                budgetRepository.findByUser_IdAndMonthAndYear(
                        user1.getId(), 11, 2026
                );

        assertTrue(result.isPresent());
        assertNotEquals(user2.getId(), result.get().getUser().getId());
    }

    @Test
    void testBudgetNotFoundForWrongYear() {

        Optional<Budget> result =
                budgetRepository.findByUser_IdAndMonthAndYear(
                        user1.getId(), 11, 2025
                );

        assertTrue(result.isEmpty());
    }
}
