
package com.expensetracker.expensetracker.controller;

import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.GlobalExceptionHandler;
import com.expensetracker.expensetracker.service.TransactionService;
import com.expensetracker.expensetracker.dto.TransactionRequestDTO;
import com.expensetracker.expensetracker.dto.TransactionResponseDTO;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private final String email = "sai@gmail.com";

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(transactionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    // Create authenticated user for every request
    private TestingAuthenticationToken authentication() {
        return new TestingAuthenticationToken(email, null);
    }

    // Common transaction
    private Transaction createTransaction() {

        User user = new User();
        user.setId(1L);
        user.setEmail(email);

        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTitle("Hostel Fees");
        transaction.setAmount(new BigDecimal("5000"));
        transaction.setCategory("Education");
        transaction.setType("EXPENSE");
        transaction.setDate(LocalDate.of(2026, 11, 26));
        transaction.setUser(user);

        return transaction;
    }

    // Common request DTO
    private TransactionRequestDTO createDTO() {

        TransactionRequestDTO dto = new TransactionRequestDTO();

        dto.setTitle("Hostel Fees");
        dto.setAmount(new BigDecimal("5000"));
        dto.setCategory("Education");
        dto.setType("EXPENSE");
        dto.setDate(LocalDate.of(2026, 11, 26));

        return dto;
    }

    // 1. GET all transactions
    @Test
    void testGetAllTransactions() throws Exception {

        when(transactionService.getAllTransactions(email))
                .thenReturn(List.of(createTransaction()));

        mockMvc.perform(get("/api/transactions")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Hostel Fees"))
                .andExpect(jsonPath("$[0].category").value("Education"))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"));

        verify(transactionService).getAllTransactions(email);
    }

    // 2. GET transaction by ID
    @Test
    void testGetTransactionById() throws Exception {

        when(transactionService.getTransactionById(1L, email))
                .thenReturn(createTransaction());

        mockMvc.perform(get("/api/transactions/1")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Hostel Fees"))
                .andExpect(jsonPath("$.amount").value(5000))
                .andExpect(jsonPath("$.userId").value(1));

        verify(transactionService).getTransactionById(1L, email);
    }

    // 3. POST create transaction
    @Test
    void testCreateTransaction() throws Exception {

        when(transactionService.createTransaction(
                any(TransactionRequestDTO.class), eq(email)))
                .thenReturn(createTransaction());

        String json = objectMapper.writeValueAsString(createDTO());

        mockMvc.perform(post("/api/transactions")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Hostel Fees"))
                .andExpect(jsonPath("$.amount").value(5000))
                .andExpect(jsonPath("$.type").value("EXPENSE"));

        verify(transactionService).createTransaction(
                any(TransactionRequestDTO.class), eq(email));
    }

    // 4. PUT update transaction
    @Test
    void testUpdateTransaction() throws Exception {

        Transaction updated = createTransaction();
        updated.setTitle("Updated Hostel Fees");
        updated.setAmount(new BigDecimal("6000"));

        TransactionRequestDTO dto = createDTO();
        dto.setTitle("Updated Hostel Fees");
        dto.setAmount(new BigDecimal("6000"));

        when(transactionService.updateTransaction(
                eq(1L), any(TransactionRequestDTO.class), eq(email)))
                .thenReturn(updated);

        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/api/transactions/1")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Hostel Fees"))
                .andExpect(jsonPath("$.amount").value(6000));

        verify(transactionService).updateTransaction(
                eq(1L), any(TransactionRequestDTO.class), eq(email));
    }

    // 5. DELETE transaction
    @Test
    void testDeleteTransaction() throws Exception {

        doNothing().when(transactionService)
                .deleteTransaction(1L, email);

        mockMvc.perform(delete("/api/transactions/1")
                        .principal(authentication()))

                .andExpect(status().isNoContent());

        verify(transactionService).deleteTransaction(1L, email);
    }

    // 6. Search transactions
    @Test
    void testSearchTransactions() throws Exception {

        when(transactionService.searchTransactions("Hostel", email))
                .thenReturn(List.of(createTransaction()));

        mockMvc.perform(get("/api/transactions/search")
                        .param("title", "Hostel")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hostel Fees"));

        verify(transactionService).searchTransactions("Hostel", email);
    }

    // 7. Filter by category
    @Test
    void testFilterByCategory() throws Exception {

        when(transactionService.filterByCategory("Education", email))
                .thenReturn(List.of(createTransaction()));

        mockMvc.perform(get("/api/transactions/filter/category")
                        .param("category", "Education")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Education"));

        verify(transactionService).filterByCategory("Education", email);
    }

    // 8. Filter by type
    @Test
    void testFilterByType() throws Exception {

        when(transactionService.filterByType("EXPENSE", email))
                .thenReturn(List.of(createTransaction()));

        mockMvc.perform(get("/api/transactions/filter/type")
                        .param("type", "EXPENSE")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("EXPENSE"));

        verify(transactionService).filterByType("EXPENSE", email);
    }

    // 9. Sort transactions
    @Test
    void testGetSortedTransactions() throws Exception {

        when(transactionService.getSortedTransactions(
                email, "date", "desc"))
                .thenReturn(List.of(createTransaction()));

        mockMvc.perform(get("/api/transactions/sort")
                        .param("sortBy", "date")
                        .param("direction", "desc")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hostel Fees"));

        verify(transactionService).getSortedTransactions(
                email, "date", "desc");
    }

    // 10. Get paginated transactions
    @Test
    void testGetPaginatedTransactions() {

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction())
        );

        when(transactionService.getTransactions(email, 0, 10))
                .thenReturn(page);

        ResponseEntity<Page<TransactionResponseDTO>> response =
                transactionController.getTransactions(
                        0, 10, authentication()
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());

        TransactionResponseDTO dto =
                response.getBody().getContent().get(0);

        assertEquals(1L, dto.getId());
        assertEquals("Hostel Fees", dto.getTitle());
        assertEquals("Education", dto.getCategory());
        assertEquals(1L, dto.getUserId());

        verify(transactionService).getTransactions(email, 0, 10);
    }

    // 11. Get advanced filtered transactions
    @Test
    void testGetAdvancedTransactions() {

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction())
        );

        when(transactionService.getAdvancedTransactions(
                email,
                "Hostel",
                "Education",
                "amount",
                "asc",
                0,
                10
        )).thenReturn(page);

        ResponseEntity<Page<TransactionResponseDTO>> response =
                transactionController.getAdvancedTransactions(
                        "Hostel",
                        "Education",
                        "amount",
                        "asc",
                        0,
                        10,
                        authentication()
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getContent().size());

        TransactionResponseDTO dto =
                response.getBody().getContent().get(0);

        assertEquals(1L, dto.getId());
        assertEquals("Hostel Fees", dto.getTitle());
        assertEquals("Education", dto.getCategory());
        assertEquals(1L, dto.getUserId());

        verify(transactionService).getAdvancedTransactions(
                email,
                "Hostel",
                "Education",
                "amount",
                "asc",
                0,
                10
        );
    }
}
