
package com.expensetracker.expensetracker.service;

import com.expensetracker.expensetracker.dto.TransactionRequestDTO;
import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.repository.TransactionRepository;
import com.expensetracker.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    // Common test data
    private User createUser() {
        User user = new User();
        user.setId(1L);
        user.setName("Sai");
        user.setEmail("sai@gmail.com");
        return user;
    }

    private TransactionRequestDTO createDTO() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setTitle("Hostel Fees");
        dto.setAmount(new BigDecimal("5000"));
        dto.setCategory("Education");
        dto.setType("EXPENSE");
        dto.setDate(LocalDate.of(2026, 11, 26));
        return dto;
    }

    private Transaction createTransaction() {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTitle("Hostel Fees");
        transaction.setAmount(new BigDecimal("5000"));
        transaction.setCategory("Education");
        transaction.setType("EXPENSE");
        transaction.setDate(LocalDate.of(2026, 11, 26));
        transaction.setUser(createUser());
        return transaction;
    }

    // 1. Service initialization
    @Test
    void testServiceIsCreated() {
        assertNotNull(transactionService);
    }

    // 2. Get all transactions
    @Test
    void testGetAllTransactions() {
        User user = createUser();

        List<Transaction> transactions = List.of(
                createTransaction(), createTransaction()
        );

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(user));

        when(transactionRepository.findAllByUser_Id(1L))
                .thenReturn(transactions);

        List<Transaction> result =
                transactionService.getAllTransactions("sai@gmail.com");

        assertEquals(2, result.size());

        verify(transactionRepository).findAllByUser_Id(1L);
    }

    // 3. Create transaction
    @Test
    void testCreateTransaction() {
        User user = createUser();

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(user));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.createTransaction(
                createDTO(), "sai@gmail.com"
        );

        assertEquals("Hostel Fees", result.getTitle());
        assertEquals(new BigDecimal("5000"), result.getAmount());
        assertEquals("Education", result.getCategory());
        assertEquals("EXPENSE", result.getType());
        assertEquals(1L, result.getUser().getId());

        verify(transactionRepository).save(any(Transaction.class));
    }

    // 4. Get transaction by ID
    @Test
    void testGetTransactionById() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findByIdAndUser_Id(1L, 1L))
                .thenReturn(Optional.of(createTransaction()));

        Transaction result =
                transactionService.getTransactionById(1L, "sai@gmail.com");

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    // 5. Transaction not found
    @Test
    void testGetTransactionByIdNotFound() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findByIdAndUser_Id(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.getTransactionById(99L, "sai@gmail.com"));
    }

    // 6. Update transaction
    @Test
    void testUpdateTransaction() {
        Transaction transaction = createTransaction();

        TransactionRequestDTO dto = createDTO();
        dto.setTitle("Updated Hostel Fees");
        dto.setAmount(new BigDecimal("6000"));

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findByIdAndUser_Id(1L, 1L))
                .thenReturn(Optional.of(transaction));

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.updateTransaction(
                1L, dto, "sai@gmail.com"
        );

        assertEquals("Updated Hostel Fees", result.getTitle());
        assertEquals(new BigDecimal("6000"), result.getAmount());

        verify(transactionRepository).save(transaction);
    }

    // 7. Delete transaction
    @Test
    void testDeleteTransaction() {
        Transaction transaction = createTransaction();

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findByIdAndUser_Id(1L, 1L))
                .thenReturn(Optional.of(transaction));

        transactionService.deleteTransaction(1L, "sai@gmail.com");

        verify(transactionRepository).delete(transaction);
    }

    // 8. Search transactions
    @Test
    void testSearchTransactions() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository
                .findAllByUser_IdAndTitleContainingIgnoreCase(1L, "Hostel"))
                .thenReturn(List.of(createTransaction()));

        List<Transaction> result =
                transactionService.searchTransactions("Hostel", "sai@gmail.com");

        assertEquals(1, result.size());
    }

    // 9. Empty search validation
    @Test
    void testSearchTransactionsWithEmptyTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.searchTransactions("", "sai@gmail.com"));
    }

    // 10. Filter by type
    @Test
    void testFilterByType() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository
                .findAllByUser_IdAndTypeIgnoreCase(1L, "EXPENSE"))
                .thenReturn(List.of(createTransaction()));

        List<Transaction> result =
                transactionService.filterByType("expense", "sai@gmail.com");

        assertEquals(1, result.size());
    }

    // 11. Invalid transaction type
    @Test
    void testFilterByInvalidType() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.filterByType("INVALID", "sai@gmail.com"));

        verifyNoInteractions(transactionRepository);
    }

    // 12. Get total by type
    @Test
    void testGetTotalByType() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.sumAmountByUserAndType(1L, "EXPENSE"))
                .thenReturn(new BigDecimal("5000"));

        BigDecimal result =
                transactionService.getTotalByType("sai@gmail.com", "EXPENSE");

        assertEquals(new BigDecimal("5000"), result);
    }

    // 13. Null total amount
    @Test
    void testGetTotalByTypeWhenNull() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.sumAmountByUserAndType(1L, "EXPENSE"))
                .thenReturn(null);

        BigDecimal result =
                transactionService.getTotalByType("sai@gmail.com", "EXPENSE");

        assertEquals(BigDecimal.ZERO, result);
    }

    // 14. Transaction count
    @Test
    void testGetTransactionCount() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.countByUser_Id(1L))
                .thenReturn(5L);

        assertEquals(5L,
                transactionService.getTransactionCount("sai@gmail.com"));
    }

    // 15. Filter by category
    @Test
    void testFilterByCategory() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository
                .findAllByUser_IdAndCategoryIgnoreCase(1L, "Education"))
                .thenReturn(List.of(createTransaction()));

        List<Transaction> result =
                transactionService.filterByCategory("Education", "sai@gmail.com");

        assertEquals(1, result.size());
    }

    // 16. Empty category validation
    @Test
    void testFilterByEmptyCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.filterByCategory("", "sai@gmail.com"));
    }

    // 17. Sorting transactions
    @Test
    void testGetSortedTransactions() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findAllByUser_Id(
                eq(1L), any(Sort.class)))
                .thenReturn(List.of(createTransaction()));

        List<Transaction> result =
                transactionService.getSortedTransactions(
                        "sai@gmail.com", "date", "desc"
                );

        assertEquals(1, result.size());
    }

    // 18. Invalid sorting field
    @Test
    void testInvalidSortingField() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getSortedTransactions(
                        "sai@gmail.com", "password", "asc"
                ));
    }

    // 19. Pagination
    @Test
    void testGetTransactions() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction())
        );

        when(transactionRepository.findAllByUser_Id(
                eq(1L), any(PageRequest.class)))
                .thenReturn(page);

        Page<Transaction> result =
                transactionService.getTransactions("sai@gmail.com", 0, 5);

        assertEquals(1, result.getTotalElements());
    }

    // 20. Invalid pagination
    @Test
    void testInvalidPagination() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactions(
                        "sai@gmail.com", -1, 5
                ));
    }

    // 21. Balance calculation
    @Test
    void testGetBalance() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.sumAmountByUserAndType(1L, "INCOME"))
                .thenReturn(new BigDecimal("20000"));

        when(transactionRepository.sumAmountByUserAndType(1L, "EXPENSE"))
                .thenReturn(new BigDecimal("5000"));

        BigDecimal result =
                transactionService.getBalance("sai@gmail.com");

        assertEquals(new BigDecimal("15000"), result);
    }

    // 22. Expenses by category
    @Test
    void testGetExpensesByCategory() {
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        List<Object[]> expenses = List.<Object[]>of(
                new Object[]{"Education", new BigDecimal("5000")}
        );

        when(transactionRepository.getExpensesByCategory(1L))
                .thenReturn(expenses);

        List<Object[]> result =
                transactionService.getExpensesByCategory("sai@gmail.com");

        assertEquals(1, result.size());
        assertEquals("Education", result.get(0)[0]);
        assertEquals(new BigDecimal("5000"), result.get(0)[1]);
    }

    // 23. Advanced transactions - no filters
    @Test
    void testGetAdvancedTransactionsWithoutFilters() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction()));

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)))
                .thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        null,
                        null,
                        "date",
                        "asc",
                        0,
                        5);

        assertEquals(1, result.getTotalElements());

        verify(transactionRepository).findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class));
    }

    // 24. Advanced transactions - search only
    @Test
    void testGetAdvancedTransactionsWithSearch() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction()));

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)))
                .thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        "Hostel",
                        null,
                        "date",
                        "asc",
                        0,
                        5);

        assertEquals(1, result.getTotalElements());
    }

    // 25. Advanced transactions - category only
    @Test
    void testGetAdvancedTransactionsWithCategory() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction()));

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)))
                .thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        null,
                        "Education",
                        "amount",
                        "desc",
                        0,
                        5);

        assertEquals(1, result.getTotalElements());
    }

    // 26. Advanced transactions - search and category
    @Test
    void testGetAdvancedTransactionsWithSearchAndCategory() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction()));

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)))
                .thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        "Hostel",
                        "Education",
                        "date",
                        "desc",
                        0,
                        5);

        assertEquals(1, result.getTotalElements());
    }

    // 27. Invalid page size - zero
    @Test
    void testInvalidPageSizeZero() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactions(
                        "sai@gmail.com", 0, 0));
    }

    // 28. Invalid page size - greater than 100
    @Test
    void testInvalidPageSizeAboveMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getTransactions(
                        "sai@gmail.com", 0, 101));
    }

    // 29. Null sorting field
    @Test
    void testNullSortingField() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getSortedTransactions(
                        "sai@gmail.com", null, "asc"));
    }

    // 30. Null sorting direction
    @Test
    void testNullSortingDirection() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getSortedTransactions(
                        "sai@gmail.com", "date", null));
    }

    // 31. Invalid sorting direction
    @Test
    void testInvalidSortingDirection() {
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.getSortedTransactions(
                        "sai@gmail.com", "date", "random"));
    }

    // 32. Null transaction type

    @Test
    void testFilterByNullType() {

        // First, make sure the user exists
        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        // Now test null transaction type
        assertThrows(IllegalArgumentException.class,
                () -> transactionService.filterByType(
                        null, "sai@gmail.com"));

        // Repository should not be called
        verifyNoInteractions(transactionRepository);
    }


    // 33. User does not exist
    @Test
    void testGetAllTransactionsWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.getAllTransactions(
                        "unknown@gmail.com"));

        verifyNoInteractions(transactionRepository);
    }

    // 34. Ascending sorting
    @Test
    void testGetSortedTransactionsAscending() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        when(transactionRepository.findAllByUser_Id(
                eq(1L), any(Sort.class)))
                .thenReturn(List.of(createTransaction()));

        List<Transaction> result =
                transactionService.getSortedTransactions(
                        "sai@gmail.com", "date", "asc");

        assertEquals(1, result.size());
    }

    // 35. Search transactions with null title
    @Test
    void testSearchTransactionsWithNullTitle() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.searchTransactions(
                        null, "sai@gmail.com"
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    // 36. Filter transactions with null category
    @Test
    void testFilterByNullCategory() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.filterByCategory(
                        null, "sai@gmail.com"
                )
        );

        verifyNoInteractions(transactionRepository);
    }

    // 37. Advanced transactions with blank search
    @Test
    void testAdvancedTransactionsWithBlankSearch() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction())
        );

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)
        )).thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        "   ",
                        null,
                        "date",
                        "asc",
                        0,
                        5
                );

        assertEquals(1, result.getTotalElements());

        verify(transactionRepository).findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)
        );
    }

    // 38. Advanced transactions with blank category
    @Test
    void testAdvancedTransactionsWithBlankCategory() {

        when(userRepository.findByEmail("sai@gmail.com"))
                .thenReturn(Optional.of(createUser()));

        Page<Transaction> page = new PageImpl<>(
                List.of(createTransaction())
        );

        when(transactionRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)
        )).thenReturn(page);

        Page<Transaction> result =
                transactionService.getAdvancedTransactions(
                        "sai@gmail.com",
                        null,
                        "   ",
                        "date",
                        "asc",
                        0,
                        5
                );

        assertEquals(1, result.getTotalElements());

        verify(transactionRepository).findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(PageRequest.class)
        );
    }

    // 39. Normalize null email
    @Test
    void testGetAllTransactionsWithNullEmail() {

        when(userRepository.findByEmail(null))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transactionService.getAllTransactions(null)
        );

        verify(userRepository).findByEmail(null);
        verifyNoInteractions(transactionRepository);
    }



}
