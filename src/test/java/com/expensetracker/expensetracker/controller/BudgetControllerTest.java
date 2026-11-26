
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.entity.Budget;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.service.BudgetService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class BudgetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BudgetService budgetService;

    private static final String EMAIL = "test@gmail.com";

    private UsernamePasswordAuthenticationToken authentication() {
        return new UsernamePasswordAuthenticationToken(
                EMAIL, "password"
        );
    }

    private Budget createBudget() {

        User user = new User();
        user.setId(1L);

        Budget budget = new Budget();
        budget.setId(1L);
        budget.setAmount(new BigDecimal("10000.00"));
        budget.setMonth(11);
        budget.setYear(2026);
        budget.setUser(user);

        return budget;
    }

    // 1. Create budget successfully
    @Test
    void testCreateBudget() throws Exception {

        Budget budget = createBudget();

        when(budgetService.createOrUpdateBudget(
                EMAIL,
                new BigDecimal("10000"),
                11,
                2026
        )).thenReturn(budget);

        mockMvc.perform(post("/api/budgets")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 10000,
                                    "month": 11,
                                    "year": 2026
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(10000))
                .andExpect(jsonPath("$.month").value(11))
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.userId").value(1));

        verify(budgetService).createOrUpdateBudget(
                EMAIL,
                new BigDecimal("10000"),
                11,
                2026
        );
    }

    // 2. Update existing budget successfully
    @Test
    void testUpdateBudget() throws Exception {

        Budget budget = createBudget();
        budget.setAmount(new BigDecimal("15000"));

        when(budgetService.createOrUpdateBudget(
                EMAIL,
                new BigDecimal("15000"),
                11,
                2026
        )).thenReturn(budget);

        mockMvc.perform(post("/api/budgets")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 15000,
                                    "month": 11,
                                    "year": 2026
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(15000));
    }

    // 3. Get budget successfully
    @Test
    void testGetBudget() throws Exception {

        Budget budget = createBudget();

        when(budgetService.getBudget(EMAIL, 11, 2026))
                .thenReturn(budget);

        mockMvc.perform(get("/api/budgets/2026/11")
                        .principal(authentication()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(10000))
                .andExpect(jsonPath("$.month").value(11))
                .andExpect(jsonPath("$.year").value(2026));

        verify(budgetService).getBudget(EMAIL, 11, 2026);
    }

    // 4. Budget not found
    @Test
    void testBudgetNotFound() throws Exception {

        when(budgetService.getBudget(EMAIL, 11, 2026))
                .thenThrow(new ResourceNotFoundException(
                        "Budget not found for this month"
                ));

        mockMvc.perform(get("/api/budgets/2026/11")
                        .principal(authentication()))
                .andExpect(status().isNotFound());
    }

    // 5. Delete budget successfully
    @Test
    void testDeleteBudget() throws Exception {

        doNothing().when(budgetService)
                .deleteBudget(EMAIL, 11, 2026);

        mockMvc.perform(delete("/api/budgets/2026/11")
                        .principal(authentication()))
                .andExpect(status().isNoContent());

        verify(budgetService).deleteBudget(EMAIL, 11, 2026);
    }

    // 6. Invalid budget amount
    @Test
    void testCreateBudgetWithInvalidAmount() throws Exception {

        mockMvc.perform(post("/api/budgets")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": -100,
                                    "month": 11,
                                    "year": 2026
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(budgetService);
    }

    // 7. Invalid month
    @Test
    void testCreateBudgetWithInvalidMonth() throws Exception {

        mockMvc.perform(post("/api/budgets")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 10000,
                                    "month": 13,
                                    "year": 2026
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(budgetService);
    }

    // 8. Verify user-specific budget retrieval
    @Test
    void testBudgetUsesAuthenticatedUserEmail() throws Exception {

        Budget budget = createBudget();

        when(budgetService.getBudget(EMAIL, 11, 2026))
                .thenReturn(budget);

        mockMvc.perform(get("/api/budgets/2026/11")
                        .principal(authentication()))
                .andExpect(status().isOk());

        verify(budgetService, times(1))
                .getBudget(EMAIL, 11, 2026);
    }
}
