
package com.expensetracker.expensetracker.service;

import com.expensetracker.expensetracker.entity.Budget;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.repository.BudgetRepository;
import com.expensetracker.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BudgetService budgetService;

    private User user;
    private Budget budget;

    private final String email = "test@example.com";

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword("encodedPassword");

        budget = new Budget();
        budget.setId(1L);
        budget.setAmount(new BigDecimal("10000"));
        budget.setMonth(11);
        budget.setYear(2026);
        budget.setUser(user);
    }

    @Test
    void testCreateNewBudget() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.empty());

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Budget result = budgetService.createOrUpdateBudget(
                email,
                new BigDecimal("15000"),
                11,
                2026
        );

        assertNotNull(result);
        assertEquals(0,
                result.getAmount().compareTo(new BigDecimal("15000")));
        assertEquals(11, result.getMonth());
        assertEquals(2026, result.getYear());
        assertEquals(user, result.getUser());

        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void testUpdateExistingBudget() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.of(budget));

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Budget result = budgetService.createOrUpdateBudget(
                email,
                new BigDecimal("20000"),
                11,
                2026
        );

        assertEquals(1L, result.getId());
        assertEquals(0,
                result.getAmount().compareTo(new BigDecimal("20000")));

        verify(budgetRepository).save(budget);
    }

    @Test
    void testCreateBudgetWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                budgetService.createOrUpdateBudget(
                        email,
                        new BigDecimal("10000"),
                        11,
                        2026
                ));

        verify(budgetRepository, never()).save(any());
    }

    @Test
    void testGetBudgetSuccessfully() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.of(budget));

        Budget result = budgetService.getBudget(email, 11, 2026);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(0,
                result.getAmount().compareTo(new BigDecimal("10000")));
    }

    @Test
    void testGetBudgetWhenBudgetDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                budgetService.getBudget(email, 11, 2026));
    }

    @Test
    void testDeleteBudgetSuccessfully() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.of(budget));

        assertDoesNotThrow(() ->
                budgetService.deleteBudget(email, 11, 2026));

        verify(budgetRepository).delete(budget);
    }

    @Test
    void testDeleteBudgetWhenBudgetDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(budgetRepository.findByUser_IdAndMonthAndYear(
                1L, 11, 2026))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                budgetService.deleteBudget(email, 11, 2026));

        verify(budgetRepository, never()).delete(any());
    }

    @Test
    void testGetBudgetWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                budgetService.getBudget(email, 11, 2026));
    }
}
