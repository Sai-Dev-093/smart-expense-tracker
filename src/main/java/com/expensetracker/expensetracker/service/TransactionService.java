package com.expensetracker.expensetracker.service;

import com.expensetracker.expensetracker.dto.TransactionRequestDTO;
import com.expensetracker.expensetracker.entity.Transaction;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.repository.TransactionRepository;
import com.expensetracker.expensetracker.repository.TransactionSpecification;
import com.expensetracker.expensetracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("title", "amount", "category", "type", "date");

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Transaction createTransaction(TransactionRequestDTO dto, String email) {
        User user = findUser(email);
        Transaction transaction = new Transaction();
        copyRequest(dto, transaction);
        transaction.setUser(user);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions(String email) {
        return transactionRepository.findAllByUser_Id(findUserId(email));
    }

    public Transaction getTransactionById(Long id, String email) {
        return transactionRepository.findByIdAndUser_Id(id, findUserId(email))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found with id: " + id));
    }

    @Transactional
    public void deleteTransaction(Long id, String email) {
        transactionRepository.delete(getTransactionById(id, email));
    }

    @Transactional
    public Transaction updateTransaction(
            Long id, TransactionRequestDTO dto, String email) {
        Transaction transaction = getTransactionById(id, email);
        copyRequest(dto, transaction);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> searchTransactions(String title, String email) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Search title must not be empty");
        }
        return transactionRepository.findAllByUser_IdAndTitleContainingIgnoreCase(
                findUserId(email), title.trim());
    }

    public List<Transaction> filterByCategory(String category, String email) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be empty");
        }
        return transactionRepository.findAllByUser_IdAndCategoryIgnoreCase(
                findUserId(email), category.trim());
    }

    public List<Transaction> filterByType(String type, String email) {
        return transactionRepository.findAllByUser_IdAndTypeIgnoreCase(
                findUserId(email), normalizeType(type));
    }

    public List<Transaction> getSortedTransactions(
            String email, String sortBy, String direction) {
        validateSort(sortBy, direction);
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return transactionRepository.findAllByUser_Id(findUserId(email), sort);
    }

    public Page<Transaction> getTransactions(String email, int page, int size) {
        validatePagination(page, size);
        return transactionRepository.findAllByUser_Id(
                findUserId(email), PageRequest.of(page, size));
    }

    public Page<Transaction> getAdvancedTransactions(
            String email,
            String search,
            String category,
            String sortBy,
            String direction,
            int page,
            int size) {

        validatePagination(page, size);
        validateSort(sortBy, direction);

        Specification<Transaction> specification =
                TransactionSpecification.belongsToUser(findUserId(email));

        if (search != null && !search.isBlank()) {
            specification = specification.and(
                    TransactionSpecification.hasTitle(search));
        }

        if (category != null && !category.isBlank()) {
            specification = specification.and(
                    TransactionSpecification.hasCategory(category));
        }

        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return transactionRepository.findAll(
                specification, PageRequest.of(page, size, sort));
    }

    public BigDecimal getTotalByType(String email, String type) {
        BigDecimal total = transactionRepository.sumAmountByUserAndType(
                findUserId(email), normalizeType(type));
        return total == null ? BigDecimal.ZERO : total;
    }

    public BigDecimal getBalance(String email) {
        return getTotalByType(email, "INCOME")
                .subtract(getTotalByType(email, "EXPENSE"));
    }

    public long getTransactionCount(String email) {
        return transactionRepository.countByUser_Id(findUserId(email));
    }

    public List<Object[]> getExpensesByCategory(String email) {
        return transactionRepository.getExpensesByCategory(findUserId(email));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Long findUserId(String email) {
        return findUser(email).getId();
    }

    private void copyRequest(TransactionRequestDTO dto, Transaction transaction) {
        transaction.setTitle(dto.getTitle().trim());
        transaction.setAmount(dto.getAmount());
        transaction.setCategory(dto.getCategory().trim());
        transaction.setType(normalizeType(dto.getType()));
        transaction.setDate(dto.getDate());
    }

    private String normalizeType(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Type must be INCOME or EXPENSE");
        }
        String normalized = type.trim().toUpperCase(Locale.ROOT);
        if (!normalized.equals("INCOME") && !normalized.equals("EXPENSE")) {
            throw new IllegalArgumentException("Type must be INCOME or EXPENSE");
        }
        return normalized;
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private void validateSort(String sortBy, String direction) {
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sorting field");
        }
        if (direction == null ||
                (!direction.equalsIgnoreCase("asc")
                        && !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException(
                    "Sorting direction must be asc or desc");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
