
package com.expensetracker.expensetracker.repository;

import com.expensetracker.expensetracker.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BudgetRepository
        extends JpaRepository<Budget, Long> {

    Optional<Budget> findByUser_IdAndMonthAndYear(
            Long userId,
            Integer month,
            Integer year
    );
}
