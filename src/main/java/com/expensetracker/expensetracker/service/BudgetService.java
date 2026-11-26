
package com.expensetracker.expensetracker.service;

import com.expensetracker.expensetracker.entity.Budget;
import com.expensetracker.expensetracker.entity.User;
import com.expensetracker.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.expensetracker.repository.BudgetRepository;
import com.expensetracker.expensetracker.repository.UserRepository;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private Long getUserIdFromEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return user.getId();
    }

    public BudgetService(
            BudgetRepository budgetRepository,
            UserRepository userRepository) {

        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
    }


    public Budget getBudget(
            String email,
            Integer month,
            Integer year) {

        Long userId = getUserIdFromEmail(email);

        return budgetRepository
                .findByUser_IdAndMonthAndYear(
                        userId, month, year
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Budget not found for this month"
                        )
                );
    }
    public Budget createOrUpdateBudget(
            String email,
            BigDecimal amount,
            Integer month,
            Integer year) {

        // 1. Find authenticated user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        // 2. Find existing budget for this user and month
        Budget budget = budgetRepository
                .findByUser_IdAndMonthAndYear(
                        user.getId(), month, year
                )
                .orElse(new Budget());

        // 3. Set budget details
        budget.setAmount(amount);
        budget.setMonth(month);
        budget.setYear(year);

        // 4. Assign budget ownership
        budget.setUser(user);

        // 5. Save budget
        return budgetRepository.save(budget);
    }
    public void deleteBudget(
            String email,
            Integer month,
            Integer year) {

        Long userId = getUserIdFromEmail(email);

        Budget budget = budgetRepository
                .findByUser_IdAndMonthAndYear(
                        userId, month, year
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Budget not found")
                );

        budgetRepository.delete(budget);
    }

}
