package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>,
                JpaSpecificationExecutor<Transaction> {

    List<Transaction> findAllByUser_IdAndTitleContainingIgnoreCase(
            Long userId, String title);

    List<Transaction> findAllByUser_IdAndCategoryIgnoreCase(
            Long userId, String category);

    List<Transaction> findAllByUser_IdAndTypeIgnoreCase(
            Long userId, String type);

    List<Transaction> findAllByUser_Id(Long userId);

    Page<Transaction> findAllByUser_Id(Long userId, Pageable pageable);

    List<Transaction> findAllByUser_Id(Long userId, Sort sort);

    Optional<Transaction> findByIdAndUser_Id(Long transactionId, Long userId);

    long countByUser_Id(Long userId);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.user.id = :userId
              AND UPPER(t.type) = UPPER(:type)
            """)
    BigDecimal sumAmountByUserAndType(
            @Param("userId") Long userId,
            @Param("type") String type);

    @Query("""
            SELECT t.category, SUM(t.amount)
            FROM Transaction t
            WHERE t.user.id = :userId
              AND UPPER(t.type) = 'EXPENSE'
            GROUP BY t.category
            """)
    List<Object[]> getExpensesByCategory(@Param("userId") Long userId);
}
