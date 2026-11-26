
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.exception.GlobalExceptionHandler;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.service.TransactionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerValidationTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private MockMvc mockMvc;

    private final String email = "sai@gmail.com";

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(transactionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private TestingAuthenticationToken authentication() {
        return new TestingAuthenticationToken(email, null);
    }

    // 1. Empty title should return 400
    @Test
    void testEmptyTitle() throws Exception {

        String json = """
                {
                    "title": "",
                    "amount": 500,
                    "category": "Food",
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Title is required"));

        verifyNoInteractions(transactionService);
    }

    // 2. Negative amount should return 400
    @Test
    void testNegativeAmount() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": -500,
                    "category": "Food",
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.amount")
                        .value("Amount must be greater than zero"));

        verifyNoInteractions(transactionService);
    }

    // 3. Zero amount should return 400
    @Test
    void testZeroAmount() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": 0,
                    "category": "Food",
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }

    // 4. Invalid transaction type should return 400
    @Test
    void testInvalidTransactionType() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": 500,
                    "category": "Food",
                    "type": "INVALID",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type")
                        .value("Type must be either INCOME or EXPENSE"));

        verifyNoInteractions(transactionService);
    }

    // 5. Missing date should return 400
    @Test
    void testMissingDate() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": 500,
                    "category": "Food",
                    "type": "EXPENSE"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.date").value("Date is required"));

        verifyNoInteractions(transactionService);
    }

    // 6. Missing category should return 400
    @Test
    void testMissingCategory() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": 500,
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.category")
                        .value("Category is required"));

        verifyNoInteractions(transactionService);
    }

    // 7. Transaction not found should return 404
    @Test
    void testTransactionNotFound() throws Exception {

        when(transactionService.getTransactionById(99L, email))
                .thenThrow(new ResourceNotFoundException("Transaction not found"));

        mockMvc.perform(get("/api/transactions/99")
                        .principal(authentication()))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Transaction not found"));

        verify(transactionService).getTransactionById(99L, email);
    }

    // 8. Invalid service argument should return 400
    @Test
    void testIllegalArgumentException() throws Exception {

        when(transactionService.searchTransactions("", email))
                .thenThrow(new IllegalArgumentException("Search title cannot be empty"));

        mockMvc.perform(get("/api/transactions/search")
                        .param("title", "")
                        .principal(authentication()))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Search title cannot be empty"));

        verify(transactionService).searchTransactions("", email);
    }

    // 9. Update with invalid amount should return 400
    @Test
    void testUpdateWithInvalidAmount() throws Exception {

        String json = """
                {
                    "title": "Food",
                    "amount": -100,
                    "category": "Food",
                    "type": "EXPENSE",
                    "date": "2026-11-26"
                }
                """;

        mockMvc.perform(put("/api/transactions/1")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(transactionService);
    }
}
