
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.service.TransactionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private final String email = "test@example.com";

    private UsernamePasswordAuthenticationToken authentication(String email) {
        return new UsernamePasswordAuthenticationToken(
                email, null, List.of()
        );
    }

    // 1. Test total income
    @Test
    void shouldReturnTotalIncome() throws Exception {

        when(transactionService.getTotalByType(email, "INCOME"))
                .thenReturn(new BigDecimal("50000"));

        mockMvc.perform(get("/api/dashboard/income")
                        .principal(authentication(email)))
                .andExpect(status().isOk())
                .andExpect(content().string("50000"));

        verify(transactionService).getTotalByType(email, "INCOME");
    }

    // 2. Test total expenses
    @Test
    void shouldReturnTotalExpenses() throws Exception {

        when(transactionService.getTotalByType(email, "EXPENSE"))
                .thenReturn(new BigDecimal("15000"));

        mockMvc.perform(get("/api/dashboard/expenses")
                        .principal(authentication(email)))
                .andExpect(status().isOk())
                .andExpect(content().string("15000"));

        verify(transactionService).getTotalByType(email, "EXPENSE");
    }

    // 3. Test balance
    @Test
    void shouldReturnBalance() throws Exception {

        when(transactionService.getBalance(email))
                .thenReturn(new BigDecimal("35000"));

        mockMvc.perform(get("/api/dashboard/balance")
                        .principal(authentication(email)))
                .andExpect(status().isOk())
                .andExpect(content().string("35000"));

        verify(transactionService).getBalance(email);
    }

    // 4. Test transaction count
    @Test
    void shouldReturnTransactionCount() throws Exception {

        when(transactionService.getTransactionCount(email))
                .thenReturn(10L);

        mockMvc.perform(get("/api/dashboard/count")
                        .principal(authentication(email)))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));

        verify(transactionService).getTransactionCount(email);
    }

    // 5. Test category-wise expenses
    @Test
    void shouldReturnExpensesByCategory() throws Exception {

        List<Object[]> expenses = List.of(
                new Object[]{"Food", new BigDecimal("5000")},
                new Object[]{"Travel", new BigDecimal("3000")}
        );

        when(transactionService.getExpensesByCategory(email))
                .thenReturn(expenses);

        mockMvc.perform(get("/api/dashboard/expenses-by-category")
                        .principal(authentication(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0][0]").value("Food"))
                .andExpect(jsonPath("$[0][1]").value(5000))
                .andExpect(jsonPath("$[1][0]").value("Travel"))
                .andExpect(jsonPath("$[1][1]").value(3000));

        verify(transactionService).getExpensesByCategory(email);
    }

    // 6. Test authenticated user's email
    @Test
    void shouldUseAuthenticatedUserEmail() throws Exception {

        String anotherEmail = "another@example.com";

        when(transactionService.getBalance(anotherEmail))
                .thenReturn(new BigDecimal("20000"));

        mockMvc.perform(get("/api/dashboard/balance")
                        .principal(authentication(anotherEmail)))
                .andExpect(status().isOk())
                .andExpect(content().string("20000"));

        verify(transactionService).getBalance(anotherEmail);
    }
}
