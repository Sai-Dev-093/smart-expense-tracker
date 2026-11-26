
package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.expensetracker.expensetracker.repository.TransactionRepository;
import com.expensetracker.expensetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {

        transactionRepository.deleteAll();
        userRepository.deleteAll();

        user1 = new User();
        user1.setName("Sai");
        user1.setEmail("sai@gmail.com");
        user1.setPassword("password123");

        user1 = userRepository.save(user1);

        user2 = new User();
        user2.setName("Rahul");
        user2.setEmail("rahul@gmail.com");
        user2.setPassword("password456");

        user2 = userRepository.save(user2);

        transactionRepository.save(createTransaction(
                "Hostel Fees", "5000", "Education",
                "EXPENSE", LocalDate.of(2026, 11, 1), user1
        ));

        transactionRepository.save(createTransaction(
                "Food", "2000", "Food",
                "EXPENSE", LocalDate.of(2026, 11, 2), user1
        ));

        transactionRepository.save(createTransaction(
                "Salary", "20000", "Job",
                "INCOME", LocalDate.of(2026, 11, 3), user1
        ));

        transactionRepository.save(createTransaction(
                "Shopping", "3000", "Shopping",
                "EXPENSE", LocalDate.of(2026, 11, 4), user2
        ));

        transactionRepository.flush();
    }

    // Common transaction creation method
    private Transaction createTransaction(
            String title,
            String amount,
            String category,
            String type,
            LocalDate date,
            User user) {

        Transaction transaction = new Transaction();

        transaction.setTitle(title);
        transaction.setAmount(new BigDecimal(amount));
        transaction.setCategory(category);
        transaction.setType(type);
        transaction.setDate(date);
        transaction.setUser(user);

        return transaction;
    }

    // 1. Find all transactions by user ID
    @Test
    void testFindAllByUserId() {

        List<Transaction> result =
                transactionRepository.findAllByUser_Id(user1.getId());

        assertEquals(3, result.size());
    }

    // 2. Verify user data isolation
    @Test
    void testUserDataIsolation() {

        List<Transaction> saiTransactions =
                transactionRepository.findAllByUser_Id(user1.getId());

        List<Transaction> rahulTransactions =
                transactionRepository.findAllByUser_Id(user2.getId());

        assertEquals(3, saiTransactions.size());
        assertEquals(1, rahulTransactions.size());
    }

    // 3. Find transaction by ID and user ID
    @Test
    void testFindByIdAndUserId() {

        Transaction transaction =
                transactionRepository.findAllByUser_Id(user1.getId())
                        .get(0);

        Optional<Transaction> result =
                transactionRepository.findByIdAndUser_Id(
                        transaction.getId(), user1.getId()
                );

        assertTrue(result.isPresent());
        assertEquals(transaction.getId(), result.get().getId());
    }

    // 4. Prevent another user from accessing transaction
    @Test
    void testTransactionCannotBeAccessedByAnotherUser() {

        Transaction transaction =
                transactionRepository.findAllByUser_Id(user1.getId())
                        .get(0);

        Optional<Transaction> result =
                transactionRepository.findByIdAndUser_Id(
                        transaction.getId(), user2.getId()
                );

        assertFalse(result.isPresent());
    }

    // 5. Search transaction by title
    @Test
    void testSearchByTitle() {

        List<Transaction> result =
                transactionRepository
                        .findAllByUser_IdAndTitleContainingIgnoreCase(
                                user1.getId(), "hostel"
                        );

        assertEquals(1, result.size());
        assertEquals("Hostel Fees", result.get(0).getTitle());
    }

    // 6. Filter by category
    @Test
    void testFilterByCategory() {

        List<Transaction> result =
                transactionRepository
                        .findAllByUser_IdAndCategoryIgnoreCase(
                                user1.getId(), "education"
                        );

        assertEquals(1, result.size());
        assertEquals("Education", result.get(0).getCategory());
    }

    // 7. Filter by transaction type
    @Test
    void testFilterByType() {

        List<Transaction> result =
                transactionRepository
                        .findAllByUser_IdAndTypeIgnoreCase(
                                user1.getId(), "EXPENSE"
                        );

        assertEquals(2, result.size());
    }

    // 8. Test pagination
    @Test
    void testPagination() {

        Page<Transaction> result =
                transactionRepository.findAllByUser_Id(
                        user1.getId(),
                        PageRequest.of(0, 2)
                );

        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }

    // 9. Test sorting
    @Test
    void testSorting() {

        List<Transaction> transactions =
                transactionRepository.findAllByUser_Id(
                        user1.getId(),
                        Sort.by(Sort.Direction.ASC, "amount")
                );

        assertEquals(3, transactions.size());

        assertTrue(
                transactions.get(0).getAmount()
                        .compareTo(new BigDecimal("2000.00")) == 0
        );

        assertTrue(
                transactions.get(1).getAmount()
                        .compareTo(new BigDecimal("5000.00")) == 0
        );

        assertTrue(
                transactions.get(2).getAmount()
                        .compareTo(new BigDecimal("20000.00")) == 0
        );
    }
    // 10. Count transactions
    @Test
    void testCountByUserId() {

        long count =
                transactionRepository.countByUser_Id(user1.getId());

        assertEquals(3, count);
    }

    // 11. Calculate total income
    @Test
    void testSumIncome() {

        BigDecimal result =
                transactionRepository.sumAmountByUserAndType(
                        user1.getId(), "INCOME"
                );

        assertEquals(0, result.compareTo(new BigDecimal("20000")));
    }

    // 12. Calculate total expenses
    @Test
    void testSumExpenses() {

        BigDecimal result =
                transactionRepository.sumAmountByUserAndType(
                        user1.getId(), "EXPENSE"
                );

        assertEquals(0, result.compareTo(new BigDecimal("7000")));
    }

    // 13. Test zero total when no matching type exists
    @Test
    void testSumWhenNoMatchingType() {

        BigDecimal result =
                transactionRepository.sumAmountByUserAndType(
                        user2.getId(), "INCOME"
                );

        assertEquals(0, result.compareTo(BigDecimal.ZERO));
    }

    // 14. Test expenses grouped by category
    @Test
    void testExpensesByCategory() {

        List<Object[]> result =
                transactionRepository.getExpensesByCategory(
                        user1.getId()
                );

        assertEquals(2, result.size());

        for (Object[] row : result) {

            String category = (String) row[0];
            BigDecimal amount = (BigDecimal) row[1];

            if (category.equals("Education")) {
                assertEquals(0, amount.compareTo(
                        new BigDecimal("5000")
                ));
            }

            if (category.equals("Food")) {
                assertEquals(0, amount.compareTo(
                        new BigDecimal("2000")
                ));
            }
        }
    }
}
